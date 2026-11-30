package com.mycompany.fixit;

import static org.junit.jupiter.api.Assertions.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;

class ClientHandlerTest {
    @Test
    void orderOwnershipComesFromRegisteredConnection() throws Exception {
        Inventory inventory = new Inventory();
        try (TestConnection connection = new TestConnection(inventory, "alice")) {
            int before = inventory.findItem("Mouse").getQuantity();
            connection.out.println("ORDER:bob|Mouse|1");

            assertTrue(connection.in.readLine().startsWith("ORDER_FAIL:"));
            assertEquals(before, inventory.findItem("Mouse").getQuantity());
        }
    }

    @Test
    void duplicateLinesAreAggregatedBeforeStockValidation() throws Exception {
        Inventory inventory = new Inventory();
        try (TestConnection connection = new TestConnection(inventory, "alice")) {
            int before = inventory.findItem("Mouse").getQuantity();
            connection.out.println("ORDER:alice|Mouse|8;Mouse|8");

            assertTrue(connection.in.readLine().startsWith("ORDER_FAIL:"));
            assertEquals(before, inventory.findItem("Mouse").getQuantity());

            connection.out.println("ORDER:alice|Mouse|2;Mouse|3");
            assertTrue(connection.in.readLine().startsWith("ORDER_OK:"));
            assertTrue(connection.in.readLine().startsWith("STOCK:"));
            assertTrue(connection.in.readLine().startsWith("ORDER_HISTORY:"));
            assertEquals(before - 5, inventory.findItem("Mouse").getQuantity());
        }
    }


    @Test
    void cancellationIsOwnerBoundAndRestoresStockOnlyOnce() throws Exception {
        Inventory inventory = new Inventory();
        try (TestConnection connection = new TestConnection(inventory, "alice")) {
            int before = inventory.findItem("Mouse").getQuantity();
            connection.out.println("ORDER:alice|Mouse|2");
            String orderReply = connection.in.readLine();
            assertTrue(orderReply.startsWith("ORDER_OK:"));
            String orderId = orderReply.substring("ORDER_OK:".length());
            connection.in.readLine(); // STOCK
            connection.in.readLine(); // ORDER_HISTORY

            connection.out.println("CANCEL:bob|" + orderId);
            assertTrue(connection.in.readLine().startsWith("CANCEL_FAIL:"));
            assertEquals(before - 2, inventory.findItem("Mouse").getQuantity());

            connection.out.println("CANCEL:alice|" + orderId);
            assertEquals("CANCEL_OK:" + orderId, connection.in.readLine());
            assertTrue(connection.in.readLine().startsWith("STOCK:"));
            assertTrue(connection.in.readLine().startsWith("ORDER_HISTORY:"));
            assertEquals(before, inventory.findItem("Mouse").getQuantity());

            connection.out.println("CANCEL:alice|" + orderId);
            assertTrue(connection.in.readLine().startsWith("CANCEL_FAIL:"));
            assertEquals(before, inventory.findItem("Mouse").getQuantity());
        }
    }

    private static final class TestConnection implements AutoCloseable {
        private final Socket client;
        private final Thread handlerThread;
        private final BufferedReader in;
        private final PrintWriter out;

        private TestConnection(Inventory inventory, String username) throws Exception {
            try (ServerSocket listener = new ServerSocket(0)) {
                client = new Socket("127.0.0.1", listener.getLocalPort());
                Socket serverSide = listener.accept();
                client.setSoTimeout(3000);
                List<ClientHandler> clients = new CopyOnWriteArrayList<>();
                ClientHandler handler = new ClientHandler(serverSide, clients, inventory);
                clients.add(handler);
                handlerThread = new Thread(handler, "fixit-test-client-handler");
                handlerThread.start();
            }
            in = new BufferedReader(new InputStreamReader(
                    client.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8);
            out.println("CONNECT:" + username);
            assertEquals("STATUS:CONNECTED_SUCCESS", in.readLine());
            assertTrue(in.readLine().startsWith("STOCK:"));
        }

        @Override
        public void close() throws Exception {
            client.close();
            handlerThread.join(3000);
        }
    }
}
