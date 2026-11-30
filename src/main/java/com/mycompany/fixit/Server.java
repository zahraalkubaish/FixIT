package com.mycompany.fixit;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class Server {
    private static final int PORT = Integer.getInteger("fixit.server.port", 2355);
    private static final int MAX_CLIENTS = 50;
    private static final int QUEUED_CONNECTIONS = 100;

    private static final List<ClientHandler> connectedClients = new CopyOnWriteArrayList<>();
    private static final Inventory inventory = new Inventory();

    private static final ThreadPoolExecutor clientPool = new ThreadPoolExecutor(
            MAX_CLIENTS,
            MAX_CLIENTS,
            0L,
            TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(QUEUED_CONNECTIONS),
            runnable -> {
                Thread thread = new Thread(runnable, "fixit-client-handler");
                thread.setDaemon(false);
                return thread;
            },
            new ThreadPoolExecutor.AbortPolicy()
    );

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            clientPool.shutdown();
            try {
                if (!clientPool.awaitTermination(5, TimeUnit.SECONDS)) {
                    clientPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                clientPool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }, "fixit-server-shutdown"));

        PartPassportHttpServer passportHttp = null;
        try {
            int passportPort = Integer.getInteger("fixit.passport.port", 2356);
            passportHttp = new PartPassportHttpServer(ClientHandler.partPassportStore(), passportPort);
            passportHttp.start();
            System.out.println("FixIT Part Passport HTTP viewer listening on port " + passportPort);
        } catch (IOException ex) {
            System.err.println("Part Passport HTTP viewer could not start: " + ex.getMessage());
        }

        try (ServerSocket server = new ServerSocket()) {
            server.setReuseAddress(true);
            server.bind(new InetSocketAddress(PORT));
            System.out.println("FixIT Server listening on port " + PORT);

            while (!server.isClosed()) {
                Socket clientSocket = server.accept();
                clientSocket.setKeepAlive(true);
                clientSocket.setTcpNoDelay(true);

                ClientHandler handler = new ClientHandler(
                        clientSocket, connectedClients, inventory);
                connectedClients.add(handler);

                try {
                    clientPool.execute(handler);
                    System.out.println("Client connected: "
                            + clientSocket.getInetAddress().getHostAddress());
                } catch (RejectedExecutionException e) {
                    connectedClients.remove(handler);
                    try {
                        clientSocket.close();
                    } catch (IOException closeError) {
                        System.err.println("Could not close rejected connection: "
                                + closeError.getMessage());
                    }
                    System.err.println("Connection rejected: server capacity reached.");
                }
            }
        } catch (IOException e) {
            System.err.println("FixIT server stopped: " + e.getMessage());
        } finally {
            if (passportHttp != null) passportHttp.stop();
            clientPool.shutdown();
        }
    }
}
