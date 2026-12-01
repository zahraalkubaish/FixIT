package com.mycompany.fixit;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Handles one client connection. The connection's registered username is the
 * identity used for every order operation; client-supplied ownership fields
 * are checked for compatibility but are never trusted as authority.
 */
public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private final List<ClientHandler> clientsList;
    private final Inventory inventory;
    private static final Map<String, CopyOnWriteArrayList<Order>> ordersByUser =
            new ConcurrentHashMap<>();
    private static final RepairTicketStore ticketStore =
            new RepairTicketStore(FixITDataDirectory.resolve("repair-tickets.tsv"));
    private static final PartPassportStore partPassportStore =
            new PartPassportStore(FixITDataDirectory.directory());

    public volatile PrintWriter out;
    private BufferedReader in;
    private volatile String username;

    public ClientHandler(Socket socket, List<ClientHandler> clientsList, Inventory inventory) {
        this.clientSocket = socket;
        this.clientsList = clientsList;
        this.inventory = inventory;
    }

    public static PartPassportStore partPassportStore() { return partPassportStore; }

    public String getUsername() {
        return username;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(
                    clientSocket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(
                    clientSocket.getOutputStream(), StandardCharsets.UTF_8), true);

            String request;
            while ((request = in.readLine()) != null) {
                if (request.length() > 16_384) {
                    send("STATUS:REQUEST_TOO_LARGE");
                    break;
                }

                if (request.startsWith("CONNECT:")) {
                    handleConnect(request.substring("CONNECT:".length()).trim());
                } else if (username == null) {
                    send("STATUS:NOT_CONNECTED");
                } else if (request.equals("GET_STOCK")) {
                    send(inventory.toProtocolString());
                } else if (request.startsWith("ORDER:")) {
                    handleOrder(request.substring("ORDER:".length()).trim());
                } else if (request.startsWith("CANCEL:")) {
                    handleCancel(request.substring("CANCEL:".length()).trim());
                } else if (request.equals("GET_ORDERS")) {
                    sendOrderHistory();
                } else if (request.startsWith("TICKET_CREATE:")) {
                    handleCreateTicket(request.substring("TICKET_CREATE:".length()));
                } else if (request.equals("GET_TICKETS")) {
                    sendRepairTickets();
                } else if (request.equals("PART_BATCH_LIST")) {
                    sendPartBatches();
                } else if (request.startsWith("PART_BATCH_CREATE:")) {
                    createPartBatch(request.substring("PART_BATCH_CREATE:".length()));
                } else if (request.startsWith("PART_TEST_ADD:")) {
                    addPartTest(request.substring("PART_TEST_ADD:".length()));
                } else if (request.startsWith("PART_TEST_LIST:")) {
                    sendPartTests(request.substring("PART_TEST_LIST:".length()).trim());
                } else if (request.startsWith("PART_PASSPORT_FOR_BATCH:")) {
                    sendPassportCode(request.substring("PART_PASSPORT_FOR_BATCH:".length()).trim());
                } else if (request.startsWith("PART_REPAIR_LINK:")) {
                    linkPartRepair(request.substring("PART_REPAIR_LINK:".length()));
                } else if (request.startsWith("PART_BATCH_BLOCK:")) {
                    blockPartBatch(request.substring("PART_BATCH_BLOCK:".length()));
                } else if (request.equals("PART_REPAIR_HISTORY")) {
                    sendPartRepairHistory();
                } else {
                    send("STATUS:UNKNOWN_COMMAND");
                }
            }
        } catch (IOException e) {
            System.err.println("Client connection ended: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void handleConnect(String name) {
        if (username != null) {
            send("STATUS:ALREADY_CONNECTED");
            return;
        }
        if (name.isEmpty() || name.length() > 40
                || name.contains(":") || name.contains("|") || name.contains(";")
                || name.chars().anyMatch(Character::isISOControl)) {
            send("STATUS:CONNECT_FAILED");
            return;
        }

        synchronized (clientsList) {
            if (isNameTaken(name)) {
                send("STATUS:CONNECT_FAILED");
                return;
            }
            username = name;
            send("STATUS:CONNECTED_SUCCESS");
            send(inventory.toProtocolString());
        }
    }

    private boolean isNameTaken(String name) {
        for (ClientHandler client : clientsList) {
            String registeredName = client.username;
            if (client != this && registeredName != null
                    && name.equalsIgnoreCase(registeredName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Backward-compatible wire format: ORDER:<username>|<name>|<qty>;...
     * The supplied username must match this connection's registered identity.
     */
    private void handleOrder(String body) {
        int separator = body.indexOf('|');
        if (separator < 0) {
            send("ORDER_FAIL:bad request");
            return;
        }

        String claimedUser = body.substring(0, separator).trim();
        if (!username.equals(claimedUser)) {
            send("ORDER_FAIL:order owner does not match this connection");
            return;
        }

        String cartBody = body.substring(separator + 1);
        Map<String, Integer> quantities = new LinkedHashMap<>();
        try {
            for (String part : cartBody.split(";")) {
                if (part.trim().isEmpty()) {
                    continue;
                }
                String[] fields = part.split("\\|", -1);
                if (fields.length != 2) {
                    throw new IllegalArgumentException("invalid cart line");
                }
                String itemName = fields[0].trim();
                int quantity = Integer.parseInt(fields[1].trim());
                if (itemName.isEmpty() || quantity <= 0 || quantity > 1000) {
                    throw new IllegalArgumentException("invalid item quantity");
                }
                int combined = Math.addExact(quantities.getOrDefault(itemName, 0), quantity);
                if (combined > 1000) {
                    throw new IllegalArgumentException("quantity limit exceeded");
                }
                quantities.put(itemName, combined);
            }
        } catch (RuntimeException ex) {
            send("ORDER_FAIL:invalid cart format or quantity");
            return;
        }

        if (quantities.isEmpty()) {
            send("ORDER_FAIL:empty cart");
            return;
        }

        List<Order.Line> requested = new ArrayList<>();
        synchronized (inventory) {
            // Validate the complete, de-duplicated order before changing any stock.
            for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
                Item item = inventory.findItem(entry.getKey());
                if (item == null) {
                    send("ORDER_FAIL:unknown item " + entry.getKey());
                    return;
                }
                if (item.getQuantity() < entry.getValue()) {
                    send("ORDER_FAIL:not enough stock for " + entry.getKey());
                    return;
                }
                requested.add(new Order.Line(item.getName(), entry.getValue(), item.getPrice()));
            }

            // All lines have passed validation while the inventory lock is held.
            for (Order.Line line : requested) {
                boolean reduced = inventory.reduceStock(line.getName(), line.getQty());
                if (!reduced) {
                    // Defensive guard; this should be unreachable under the inventory lock.
                    for (Order.Line rollback : requested) {
                        if (rollback == line) {
                            break;
                        }
                        inventory.restoreStock(rollback.getName(), rollback.getQty());
                    }
                    send("ORDER_FAIL:inventory changed; please retry");
                    return;
                }
            }
        }

        Order order = new Order(username, requested);
        ordersByUser.computeIfAbsent(username, key -> new CopyOnWriteArrayList<>()).add(order);

        send("ORDER_OK:" + order.getOrderId());
        broadcastStock();
        sendOrderHistory();
    }

    /**
     * Backward-compatible wire format: CANCEL:<username>|<orderId>.
     * Authorization is based on the registered connection, not the request.
     */
    private void handleCancel(String body) {
        int separator = body.indexOf('|');
        if (separator < 0) {
            send("CANCEL_FAIL:bad request");
            return;
        }

        String claimedUser = body.substring(0, separator).trim();
        String orderId = body.substring(separator + 1).trim();
        if (!username.equals(claimedUser)) {
            send("CANCEL_FAIL:order owner does not match this connection");
            return;
        }

        List<Order> userOrders = ordersByUser.get(username);
        if (userOrders == null) {
            send("CANCEL_FAIL:no orders");
            return;
        }

        Order target = null;
        for (Order order : userOrders) {
            if (order.getOrderId().equals(orderId)) {
                target = order;
                break;
            }
        }
        if (target == null) {
            send("CANCEL_FAIL:order not found");
            return;
        }

        synchronized (target) {
            if (!"CONFIRMED".equals(target.getStatus())) {
                send("CANCEL_FAIL:already cancelled");
                return;
            }

            synchronized (inventory) {
                for (Order.Line line : target.getLines()) {
                    inventory.restoreStock(line.getName(), line.getQty());
                }
                target.setStatus("CANCELLED");
            }
        }

        send("CANCEL_OK:" + orderId);
        broadcastStock();
        sendOrderHistory();
    }

    /**
     * Creates a service request for the identity registered on this socket.
     * Payload fields are URL-encoded to prevent delimiter injection.
     */
    private void handleCreateTicket(String payload) {
        String[] fields = payload.split("\\|", -1);
        if (fields.length != 3) {
            send("TICKET_FAIL:invalid request");
            return;
        }
        try {
            String device = Protocol.dec(fields[0]).trim();
            String issue = Protocol.dec(fields[1]).trim();
            String priority = Protocol.dec(fields[2]).trim();
            if (device.isEmpty() || device.length() > 100
                    || issue.isEmpty() || issue.length() > 500
                    || priority.length() > 20) {
                throw new IllegalArgumentException("invalid ticket fields");
            }
            RepairTicket ticket = ticketStore.create(username, device, issue, priority);
            send("TICKET_OK:" + Protocol.enc(ticket.getTicketId()));
        } catch (RuntimeException ex) {
            send("TICKET_FAIL:please check the device and issue details");
        }
    }

    private void sendRepairTickets() {
        StringBuilder body = new StringBuilder("TICKETS:");
        boolean first = true;
        for (RepairTicket ticket : ticketStore.forCustomer(username)) {
            if (!first) body.append(';');
            first = false;
            body.append(String.join("~",
                    Protocol.enc(ticket.getTicketId()),
                    Protocol.enc(ticket.getDeviceModel()),
                    Protocol.enc(ticket.getIssueSummary()),
                    Protocol.enc(ticket.getPriority()),
                    ticket.getStatus().name(),
                    Protocol.enc(ticket.getCreatedAt().toString())));
        }
        send(body.toString());
    }


    private void createPartBatch(String payload) {
        String[] f = payload.split("\\|", -1);
        if (f.length != 7) { send("PART_FAIL:Invalid batch details."); return; }
        try {
            PartBatch batch = partPassportStore.createBatch(
                    Protocol.dec(f[0]), Protocol.dec(f[1]), Protocol.dec(f[2]),
                    PartBatch.SourceType.valueOf(Protocol.dec(f[3])),
                    PartBatch.QualityTier.valueOf(Protocol.dec(f[4])),
                    Protocol.dec(f[5]), Integer.parseInt(Protocol.dec(f[6])), username);
            send("PART_OK:Batch created:" + Protocol.enc(batch.batchCode()));
            sendPartBatches();
        } catch (RuntimeException ex) {
            send("PART_FAIL:" + Protocol.enc(ex.getMessage() == null ? "Could not create batch." : ex.getMessage()));
        }
    }

    private void sendPartBatches() {
        StringBuilder body = new StringBuilder("PART_BATCHES:");
        boolean first = true;
        for (PartBatch b : partPassportStore.allBatches()) {
            if (!first) body.append(';');
            first = false;
            String code = partPassportStore.passportForBatch(b.batchId()).map(PartPassport::publicCode).orElse("");
            body.append(String.join("~", Protocol.enc(b.batchId()), Protocol.enc(b.batchCode()),
                    Protocol.enc(b.productName()), Protocol.enc(b.supplierName()), b.sourceType().name(),
                    b.qualityTier().name(), String.valueOf(b.warrantyDays()), Protocol.enc(code),
                    String.valueOf(b.blocked())));
        }
        send(body.toString());
    }

    private void addPartTest(String payload) {
        String[] f = payload.split("\\|", -1);
        if (f.length != 7) { send("PART_FAIL:Invalid test details."); return; }
        try {
            PartTest test = PartTest.create(Protocol.dec(f[0]), Protocol.dec(f[1]),
                    Protocol.dec(f[2]), Protocol.dec(f[3]), Protocol.dec(f[4]),
                    PartTest.Status.valueOf(Protocol.dec(f[5])), username, Protocol.dec(f[6]));
            partPassportStore.addTest(test, username);
            send("PART_OK:Test record saved.");
            sendPartBatches();
        } catch (RuntimeException ex) {
            send("PART_FAIL:" + Protocol.enc(ex.getMessage() == null ? "Could not save test." : ex.getMessage()));
        }
    }

    private void sendPartTests(String encodedBatchId) {
        String batchId;
        try { batchId = Protocol.dec(encodedBatchId); }
        catch (RuntimeException ex) { send("PART_FAIL:Invalid batch reference."); return; }
        if (partPassportStore.batch(batchId).isEmpty()) {
            send("PART_FAIL:Batch not found.");
            return;
        }
        StringBuilder body = new StringBuilder("PART_TEST_LIST:");
        boolean first = true;
        for (PartTest test : partPassportStore.testsFor(batchId)) {
            if (!first) body.append(';');
            first = false;
            body.append(String.join("~", Protocol.enc(test.testType()),
                    Protocol.enc(test.expectedCriteria()), Protocol.enc(test.measuredValue()),
                    Protocol.enc(test.unit()), test.status().name(), Protocol.enc(test.testedBy()),
                    Protocol.enc(test.testedAt().toString()), Protocol.enc(test.notes())));
        }
        send(body.toString());
    }

    private void sendPassportCode(String batchId) {
        String code = partPassportStore.passportForBatch(Protocol.dec(batchId))
                .map(PartPassport::publicCode).orElse("");
        if (code.isBlank()) send("PART_FAIL:Passport not found.");
        else send("PART_PASSPORT_CODE:" + Protocol.enc(code));
    }

    private void linkPartRepair(String payload) {
        String[] f = payload.split("\\|", -1);
        if (f.length != 4) { send("PART_FAIL:Invalid repair link details."); return; }
        try {
            String ticketId = Protocol.dec(f[0]);
            boolean owned = ticketStore.forCustomer(username).stream()
                    .anyMatch(ticket -> ticket.getTicketId().equals(ticketId));
            if (!owned) throw new IllegalArgumentException("Repair ticket not found for this account.");
            PartRepairRecord record = partPassportStore.linkRepair(ticketId, Protocol.dec(f[1]),
                    username, PartTest.Status.valueOf(Protocol.dec(f[2])), Protocol.dec(f[3]), username);
            send("PART_OK:Repair linked:" + Protocol.enc(record.recordId()));
        } catch (RuntimeException ex) {
            send("PART_FAIL:" + Protocol.enc(ex.getMessage() == null ? "Could not link repair." : ex.getMessage()));
        }
    }

    private void blockPartBatch(String payload) {
        String[] fields = payload.split("\\|", -1);
        if (fields.length != 2) { send("PART_FAIL:Invalid batch block request."); return; }
        try {
            PartBatch batch = partPassportStore.blockBatch(Protocol.dec(fields[0]),
                    Protocol.dec(fields[1]), username);
            send("PART_OK:Batch blocked:" + Protocol.enc(batch.batchCode()));
            sendPartBatches();
        } catch (RuntimeException ex) {
            send("PART_FAIL:" + Protocol.enc(ex.getMessage() == null ? "Could not block batch." : ex.getMessage()));
        }
    }

    private void sendPartRepairHistory() {
        java.util.Set<String> ownedTicketIds = ticketStore.forCustomer(username).stream()
                .map(RepairTicket::getTicketId).collect(java.util.stream.Collectors.toSet());
        StringBuilder body = new StringBuilder("PART_REPAIR_HISTORY:");
        boolean first = true;
        for (PartRepairRecord record : partPassportStore.repairsForTickets(ownedTicketIds)) {
            PartBatch batch = partPassportStore.batch(record.batchId()).orElse(null);
            if (batch == null) continue;
            if (!first) body.append(';');
            first = false;
            body.append(String.join("~", Protocol.enc(record.recordId()),
                    Protocol.enc(record.ticketId()), Protocol.enc(batch.batchCode()),
                    Protocol.enc(batch.productName()), Protocol.enc(record.installedAt().toString()),
                    record.postInstallStatus().name(), Protocol.enc(record.warrantyEnd().toString()),
                    Protocol.enc(record.notes())));
        }
        send(body.toString());
    }

    private void sendOrderHistory() {
        List<Order> userOrders = ordersByUser.get(username);
        StringBuilder message = new StringBuilder("ORDER_HISTORY:");
        if (userOrders != null) {
            for (Order order : userOrders) {
                message.append(order.toProtocol()).append(';');
            }
        }
        send(message.toString());
    }

    private void broadcastToAll(String message) {
        for (ClientHandler client : clientsList) {
            PrintWriter writer = client.out;
            if (writer != null && client.username != null) {
                synchronized (writer) {
                    writer.println(message);
                }
            }
        }
    }

    private void broadcastStock() {
        broadcastToAll(inventory.toProtocolString());
    }

    private void send(String message) {
        PrintWriter writer = out;
        if (writer != null) {
            synchronized (writer) {
                writer.println(message);
                if (writer.checkError()) {
                    System.err.println("Failed to write to client " + username);
                }
            }
        }
    }

    private void cleanup() {
        clientsList.remove(this);
        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing client input: " + e.getMessage());
        }
        if (out != null) {
            out.close();
        }
        try {
            if (clientSocket != null) {
                clientSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing client socket: " + e.getMessage());
        }
        System.out.println("Client disconnected"
                + (username != null ? ": " + username : "."));
    }
}
