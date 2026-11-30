package com.mycompany.fixit;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RepairTicketStoreTest {
    @TempDir Path tempDir;

    @Test
    void persistsTicketsAndScopesHistoryToCustomer() throws Exception {
        Path file = tempDir.resolve("tickets.tsv");
        RepairTicketStore first = new RepairTicketStore(file);
        RepairTicket created = first.create("CustomerA", "Laptop X", "Does not power on", "High");

        RepairTicketStore reloaded = new RepairTicketStore(file);
        assertEquals(1, reloaded.forCustomer("CustomerA").size());
        assertEquals(0, reloaded.forCustomer("CustomerB").size());

        RepairTicket restored = reloaded.forCustomer("CustomerA").get(0);
        assertEquals(created.getTicketId(), restored.getTicketId());
        assertEquals("Laptop X", restored.getDeviceModel());
        assertEquals("Does not power on", restored.getIssueSummary());
        assertEquals("High", restored.getPriority());
        assertEquals(RepairTicket.Status.OPEN, restored.getStatus());
        assertTrue(Files.size(file) > 0);
    }

    @Test
    void rejectsOversizedAndControlCharacterFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new RepairTicket("user", "x".repeat(101), "issue", "Standard"));
        assertThrows(IllegalArgumentException.class,
                () -> new RepairTicket("user", "laptop", "issue\\nmalicious", "Standard"));
    }
}
