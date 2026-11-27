package com.mycompany.fixit;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    // Port number on which the server listens for client connections
    private static final int PORT = 2355;

    // Thread-safe list of all connected clients (safe for add/remove/iterate from many threads)
    private static final List<ClientHandler> connectedClients = new CopyOnWriteArrayList<>();

    // One shared inventory for the whole server (all clients see the same stock)
    private static final Inventory inventory = new Inventory();

    public static void main(String[] args) {
        ServerSocket server = null;
        try {
            // Create an unbound socket first, so setReuseAddress takes effect before binding
            server = new ServerSocket();
            server.setReuseAddress(true);
            server.bind(new InetSocketAddress(PORT));
            System.out.println("FixIT Server is running and listening on port " + PORT + "...");

            // Infinite loop: accept an unlimited number of clients, one thread per client
            while (true) {
                Socket clientSocket = server.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress().getHostAddress());

                ClientHandler handler = new ClientHandler(clientSocket, connectedClients, inventory);
                connectedClients.add(handler);

                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (server != null) {
                try {
                    server.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
