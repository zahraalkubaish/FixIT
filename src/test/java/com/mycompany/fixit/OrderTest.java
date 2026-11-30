package com.mycompany.fixit;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.List;

class OrderTest {
    @Test
    void orderIdsAreUniqueAndProtocolRoundTrips() {
        List<Order.Line> lines = List.of(
                new Order.Line("Router", 2, 200.0),
                new Order.Line("Mouse", 1, 60.0));

        Order first = new Order("demo-user", lines);
        Order second = new Order("demo-user", lines);

        assertNotEquals(first.getOrderId(), second.getOrderId());
        Order restored = Order.fromProtocol(first.toProtocol());
        assertEquals(first.getOrderId(), restored.getOrderId());
        assertEquals(first.getUsername(), restored.getUsername());
        assertEquals(460.0, restored.getTotal(), 0.001);
        assertEquals("CONFIRMED", restored.getStatus());
    }
}
