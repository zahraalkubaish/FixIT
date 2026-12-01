package com.mycompany.fixit;

import java.awt.EventQueue;
import java.net.InetSocketAddress;
import java.net.Socket;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

/**
 * One-click local desktop launcher. Starts the local FixIT server and then
 * opens the existing connection screen against localhost.
 */
public final class FixITApp {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = Integer.getInteger("fixit.server.port", 2355);

    private FixITApp() { }

    public static void main(String[] args) {
        System.setProperty("fixit.server.host", HOST);
        Thread serverThread = new Thread(() -> Server.main(new String[0]), "fixit-embedded-server");
        serverThread.setDaemon(true);
        serverThread.start();

        if (!waitForServer()) {
            EventQueue.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "FixIT could not start its local server on port " + PORT
                            + ". Close any other FixIT server and open the app again.",
                    "FixIT startup error",
                    JOptionPane.ERROR_MESSAGE));
            return;
        }

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) { }

        EventQueue.invokeLater(() -> new ConnectFrame().setVisible(true));
    }

    private static boolean waitForServer() {
        long deadline = System.currentTimeMillis() + 8000;
        while (System.currentTimeMillis() < deadline) {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(HOST, PORT), 300);
                return true;
            } catch (Exception ignored) {
                try { Thread.sleep(150); }
                catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        return false;
    }
}
