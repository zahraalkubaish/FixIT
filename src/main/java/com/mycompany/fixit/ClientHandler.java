package com.mycompany.fixit;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private final List<ClientHandler> clientsList;
    private final Inventory inventory;
    private static final Map<String, List<Order>> ordersByUser = new ConcurrentHashMap<>();
    public volatile PrintWriter out;   // volatile: written by this thread, read by other threads
    private BufferedReader in;
    private volatile String username;  // null until the client registers successfully

    public ClientHandler(Socket socket, List<ClientHandler> clientsList, Inventory inventory) {
        this.clientSocket = socket;
        this.clientsList = clientsList;
        this.inventory = inventory;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public void run() {
        try {
            // UTF-8 streams so Arabic text works correctly
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true);

            String request;
            while ((request = in.readLine()) != null) {
                System.out.println("Received from client: " + request);

                if (request.startsWith("CONNECT:")) {
                    handleConnect(request.substring(8).trim());
                } else if (username == null) {
                    // Ignore any request from a client that has not registered yet
                    out.println("STATUS:NOT_CONNECTED");
                } else if (request.equals("GET_STOCK")) {
                    // Client asks for the current stock (e.g., to refresh the screen)
                    out.println(inventory.toProtocolString());
                } else if (request.startsWith("ORDER:")) {
                    //  Function 4 (confirm order) + Function 5 (update stock)
                    handleOrder(request.substring(6).trim());
                } else if (request.startsWith("CANCEL:")) {
                    //  Functions 6, 7, 8 (cancel + confirm + update)
                    handleCancel(request.substring(7).trim());
                } else if (request.equals("GET_ORDERS")) {
                    //  client asks for its own order history
                    sendOrderHistory();
                } else {
                    
                    System.out.println("Unknown command from " + username + ": " + request);
                }
            }
        } catch (IOException e) {
            System.err.println("Connection error with client: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    // Register the username if valid and not already used
    private void handleConnect(String name) {
        // synchronized so two clients can't take the same name at the same moment
        synchronized (clientsList) {
            if (name.isEmpty() || isNameTaken(name)) {
                out.println("STATUS:CONNECT_FAILED");
                System.out.println("Registration rejected for name: '" + name + "'");
            } else {
                this.username = name;
                out.println("STATUS:CONNECTED_SUCCESS");
                // Send the full stock right after connecting so the client can show categories/items
                out.println(inventory.toProtocolString());
                System.out.println("User registered successfully: " + username);
            }
        }
    }

    private boolean isNameTaken(String name) {
        for (ClientHandler c : clientsList) {
            if (c != this && name.equalsIgnoreCase(c.username)) {
                return true;
            }
        }
        return false;
    }
      private void handleOrder(String body) {
        int bar = body.indexOf('|');
        if (bar < 0) { send("ORDER_FAIL:bad request"); return; }
        String orderingUser = body.substring(0, bar);
        String cartBody = body.substring(bar + 1);

        // Parse the requested lines.
        List<Order.Line> requested = new ArrayList<>();
        try {
            for (String part : cartBody.split(";")) {
                if (part.trim().isEmpty()) continue;
                String[] p = part.split("\\|");          // Cart.toProtocol uses "name|qty"
                String name = p[0];
                int qty = Integer.parseInt(p[1]);
                Item item = inventory.findItem(name);
                if (item == null) { send("ORDER_FAIL:unknown item " + name); return; }
                requested.add(new Order.Line(name, qty, item.getPrice()));
            }
        } catch (Exception e) {
            send("ORDER_FAIL:bad request format");
            return;
        }
        if (requested.isEmpty()) { send("ORDER_FAIL:empty cart"); return; }

        // Check stock for all items under one lock, so two clients can't take the last item
        synchronized (inventory) {
            // Step 1 — verify every line has enough stock.
            for (Order.Line l : requested) {
                Item item = inventory.findItem(l.getName());
                if (item == null || item.getQuantity() < l.getQty()) {
                    send("ORDER_FAIL:not enough stock for " + l.getName());
                    return;
                }
            }
            // Step 2 — all OK: reduce stock.
            for (Order.Line l : requested) {
                inventory.findItem(l.getName()).reduce(l.getQty());
            }
        }

        // Step 3 — create the order and store it server-side.
        Order order = new Order(orderingUser, requested);
        ordersByUser.computeIfAbsent(orderingUser, k -> new ArrayList<>()).add(order);

        // Step 4 — reply to the ordering user.
        send("ORDER_OK:" + order.getOrderId());

        // Step 5 — Function 5: broadcast the new stock to ALL clients (including this one).
        
        broadcastStock();

        // Step 6 — push the refreshed order history to the ordering user.
        sendOrderHistory();
    }

    //  Functions 6, 7, 8
    //
    // Wire format expected from the client:
    //   CANCEL:<username>|<orderId>
    //
    // Replies:
    //   CANCEL_OK:<orderId>
    //   CANCEL_FAIL:<reason>
    private void handleCancel(String body) {
        int bar = body.indexOf('|');
        if (bar < 0) { send("CANCEL_FAIL:bad request"); return; }
        String cancellingUser = body.substring(0, bar);
        String orderId = body.substring(bar + 1);

        List<Order> userOrders = ordersByUser.get(cancellingUser);
        if (userOrders == null) { send("CANCEL_FAIL:no orders"); return; }

        Order target = null;
        for (Order o : userOrders) {
            if (o.getOrderId().equals(orderId)) { target = o; break; }
        }
        if (target == null) { send("CANCEL_FAIL:order not found"); return; }
        if ("CANCELLED".equals(target.getStatus())) {
            send("CANCEL_FAIL:already cancelled");
            return;
        }

        
        synchronized (inventory) {
            for (Order.Line l : target.getLines()) {
                Item item = inventory.findItem(l.getName());
                if (item != null) item.increase(l.getQty());
            }
        }
        target.setStatus("CANCELLED");
        send("CANCEL_OK:" + orderId);
        broadcastStock();
        sendOrderHistory();
    }

    //  send this client's order history as a single line.
    //   Format: ORDER_HISTORY:<order1>;<order2>;...
    //   (each <orderN> is Order.toProtocol())
    private void sendOrderHistory() {
        List<Order> userOrders = ordersByUser.get(username);
        StringBuilder sb = new StringBuilder("ORDER_HISTORY:");
        if (userOrders != null) {
            for (Order o : userOrders) {
                sb.append(o.toProtocol()).append(";");
            }
        }
        send(sb.toString());
    }


    // Broadcast a message to all registered clients (real-time synchronization)
    private void broadcastToAll(String message) {
        for (ClientHandler aClient : clientsList) {
            PrintWriter w = aClient.out;
            if (w != null && aClient.username != null) {
                synchronized (w) {
                    w.println(message);
                }
            }
        }
    }

    // Phase 2: call this after any order/cancel so every client's screen updates
     private void broadcastStock() {
        broadcastToAll(inventory.toProtocolString());
    }
      private void send(String message) {
        if (out != null) {
            synchronized (out) {
                out.println(message);
            }
        }
    }
    // Always remove the client from the list, even if closing resources fails
    private void cleanup() {
        clientsList.remove(this);
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (clientSocket != null) clientSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("Client disconnected and removed from list"
                + (username != null ? ": " + username : "."));
    }
}