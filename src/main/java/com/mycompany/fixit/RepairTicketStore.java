package com.mycompany.fixit;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Small, dependency-free durable repository for service requests. */
public final class RepairTicketStore {
    private final Path path;
    private final List<RepairTicket> tickets = new ArrayList<>();

    public RepairTicketStore(Path path) {
        this.path = path;
        load();
    }

    public synchronized RepairTicket create(String username, String device, String issue, String priority) {
        RepairTicket ticket = new RepairTicket(username, device, issue, priority);
        tickets.add(ticket);
        if (!persist()) {
            tickets.remove(ticket);
            throw new IllegalStateException("Repair request could not be saved.");
        }
        return ticket;
    }

    public synchronized boolean exists(String ticketId) {
        return tickets.stream().anyMatch(ticket -> ticket.getTicketId().equals(ticketId));
    }

    public synchronized List<RepairTicket> forCustomer(String username) {
        List<RepairTicket> result = new ArrayList<>();
        for (RepairTicket ticket : tickets) {
            if (ticket.getCustomerUsername().equalsIgnoreCase(username)) result.add(ticket);
        }
        result.sort(Comparator.comparing(RepairTicket::getCreatedAt).reversed());
        return result;
    }

    private void load() {
        if (!Files.exists(path)) return;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split("\\t", -1);
                    if (p.length != 7) continue;
                    tickets.add(new RepairTicket(
                            Protocol.dec(p[1]), Protocol.dec(p[0]), Protocol.dec(p[2]),
                            Protocol.dec(p[3]), Protocol.dec(p[6]),
                            RepairTicket.Status.valueOf(p[4]), Instant.parse(p[5])));
                } catch (RuntimeException malformed) {
                    System.err.println("[RepairTicketStore] Skipping malformed ticket record.");
                }
            }
        } catch (IOException ex) {
            System.err.println("[RepairTicketStore] Could not load tickets: " + ex.getMessage());
        }
    }

    private boolean persist() {
        try {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            Path temp = path.resolveSibling(path.getFileName() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (RepairTicket t : tickets) {
                    writer.write(String.join("\t",
                            Protocol.enc(t.getCustomerUsername()),
                            Protocol.enc(t.getTicketId()),
                            Protocol.enc(t.getDeviceModel()),
                            Protocol.enc(t.getIssueSummary()),
                            t.getStatus().name(),
                            t.getCreatedAt().toString(),
                            Protocol.enc(t.getPriority())));
                    writer.newLine();
                }
            }
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException ex) {
            System.err.println("[RepairTicketStore] Could not persist tickets: " + ex.getMessage());
            return false;
        }
    }
}
