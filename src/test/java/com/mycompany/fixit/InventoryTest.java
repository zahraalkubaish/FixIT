package com.mycompany.fixit;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.List;

class InventoryTest {
    @Test
    void stockCannotBeReducedBelowZero() {
        Inventory inventory = new Inventory();
        Item mouse = inventory.findItem("Mouse");
        assertNotNull(mouse);
        int original = mouse.getQuantity();

        assertTrue(inventory.reduceStock("Mouse", original));
        assertFalse(inventory.reduceStock("Mouse", 1));
        assertEquals(0, mouse.getQuantity());

        inventory.restoreStock("Mouse", original);
        assertEquals(original, mouse.getQuantity());
    }

    @Test
    void stockProtocolRoundTripsAllCatalogItems() {
        Inventory inventory = new Inventory();
        List<Item> parsed = Inventory.parseProtocolString(inventory.toProtocolString());

        assertEquals(inventory.getAllItems().size(), parsed.size());
        assertTrue(parsed.stream().anyMatch(item -> item.getName().equals("Router")));
    }
}
