package com.mycompany.fixit;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.List;

class CartTest {
    @Test
    void addingItemsMergesLinesWithoutExceedingStock() {
        Cart cart = new Cart();
        Item mouse = new Item("Mouse", Inventory.CAT_ACC, 60, 5, "mouse.png");

        assertEquals(3, cart.addItem(mouse, 3));
        assertEquals(2, cart.addItem(mouse, 3));
        assertEquals(1, cart.getLines().size());
        assertEquals(5, cart.getLines().get(0).getQuantity());
        assertEquals(300.0, cart.getTotal(), 0.001);
    }

    @Test
    void quantityCanBeUpdatedWithoutExceedingStock() {
        Cart cart = new Cart();
        Item mouse = new Item("Mouse", Inventory.CAT_ACC, 60, 4, "mouse.png");
        cart.addItem(mouse, 2);

        assertTrue(cart.updateQuantity("Mouse", 3));
        assertEquals(3, cart.getLines().get(0).getQuantity());
        assertTrue(cart.updateQuantity("Mouse", 99));
        assertEquals(4, cart.getLines().get(0).getQuantity());
        assertFalse(cart.updateQuantity("Mouse", 4));
        assertFalse(cart.updateQuantity("Missing", 2));
    }

    @Test
    void stockUpdatesClampOrRemoveCartLines() {
        Cart cart = new Cart();
        Item mouse = new Item("Mouse", Inventory.CAT_ACC, 60, 5, "mouse.png");
        cart.addItem(mouse, 4);

        cart.onStockUpdate(List.of(new Item("Mouse", Inventory.CAT_ACC, 60, 2, "mouse.png")));
        assertEquals(2, cart.getLines().get(0).getQuantity());

        cart.onStockUpdate(List.of(new Item("Mouse", Inventory.CAT_ACC, 60, 0, "mouse.png")));
        assertTrue(cart.isEmpty());
    }
}
