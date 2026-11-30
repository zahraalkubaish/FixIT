package com.mycompany.fixit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/** Professional FixIT connection and sign-in screen. */
public class ConnectFrame extends JFrame {
    private static final Color NAVY = new Color(36, 52, 71);
    private static final Color MUSTARD = new Color(245, 166, 35);
    private static final Color CANVAS = new Color(239, 243, 247);
    private static final Color MUTED = new Color(104, 119, 134);

    private final JTextField usernameField = new JTextField();
    private final JTextField hostField = new JTextField(System.getProperty(
            "fixit.server.host",
            System.getenv().getOrDefault("FIXIT_SERVER_HOST", "127.0.0.1")));
    private final JTextField portField = new JTextField(
            String.valueOf(Integer.getInteger("fixit.server.port", 2355)));
    private final JButton connectButton = new JButton("Connect to FixIT");
    private final JLabel statusLabel = new JLabel("Connect to your FixIT server to continue.");

    public ConnectFrame() {
        super("FixIT | Welcome");
        buildInterface();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(720, 500));
        setSize(820, 540);
        setLocationRelativeTo(null);
    }

    private void buildInterface() {
        setLayout(new BorderLayout());
        JPanel hero = new JPanel();
        hero.setBackground(NAVY);
        hero.setPreferredSize(new Dimension(300, 0));
        hero.setBorder(new EmptyBorder(42, 30, 42, 30));
        hero.setLayout(new javax.swing.BoxLayout(hero, javax.swing.BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("FixIT");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 42));
        logo.setAlignmentX(LEFT_ALIGNMENT);
        JLabel line = new JLabel("SMART TOOLS. SEAMLESS SUPPORT.");
        line.setForeground(MUSTARD);
        line.setFont(new Font("SansSerif", Font.BOLD, 10));
        line.setAlignmentX(LEFT_ALIGNMENT);

        JLabel image = new JLabel();
        java.net.URL logoUrl = getClass().getResource(
                "/com/mycompany/fixit/images/fixit_logo_login.png");
        if (logoUrl != null) {
            ImageIcon original = new ImageIcon(logoUrl);
            image.setIcon(new ImageIcon(original.getImage().getScaledInstance(
                    160, 110, java.awt.Image.SCALE_SMOOTH)));
        }
        image.setAlignmentX(LEFT_ALIGNMENT);

        JLabel statement = new JLabel("<html><div style='width:225px'>Everything you need to keep your devices, components, and networks running.</div></html>");
        statement.setForeground(new Color(218, 226, 234));
        statement.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statement.setAlignmentX(LEFT_ALIGNMENT);

        hero.add(image);
        hero.add(javax.swing.Box.createVerticalStrut(18));
        hero.add(logo);
        hero.add(javax.swing.Box.createVerticalStrut(8));
        hero.add(line);
        hero.add(javax.swing.Box.createVerticalStrut(24));
        hero.add(statement);
        hero.add(javax.swing.Box.createVerticalGlue());
        JLabel footer = new JLabel("REPAIR SMARTER WITH FIXIT");
        footer.setForeground(new Color(166, 181, 196));
        footer.setFont(new Font("SansSerif", Font.BOLD, 9));
        hero.add(footer);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(38, 48, 38, 48));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 0);

        JLabel title = new JLabel("Welcome back");
        title.setForeground(NAVY);
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        addRow(form, g, title, 0);

        JLabel subtitle = new JLabel("Enter your details to open the FixIT store.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        addRow(form, g, subtitle, 1);

        addRow(form, g, fieldLabel("Username"), 3);
        styleField(usernameField, "Your display name");
        addRow(form, g, usernameField, 4);

        addRow(form, g, fieldLabel("Server address"), 6);
        styleField(hostField, "127.0.0.1 or server IP");
        addRow(form, g, hostField, 7);

        addRow(form, g, fieldLabel("Server port"), 9);
        styleField(portField, "2355");
        addRow(form, g, portField, 10);

        connectButton.setBackground(MUSTARD);
        connectButton.setForeground(NAVY);
        connectButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        connectButton.setFocusPainted(false);
        connectButton.setBorder(new EmptyBorder(13, 16, 13, 16));
        connectButton.addActionListener(e -> connect());
        addRow(form, g, connectButton, 12);

        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        addRow(form, g, statusLabel, 13);

        add(hero, BorderLayout.WEST);
        add(form, BorderLayout.CENTER);
        getContentPane().setBackground(CANVAS);
    }

    private void addRow(JPanel panel, GridBagConstraints g, java.awt.Component component, int row) {
        g.gridy = row;
        g.insets = new Insets(row == 0 ? 0 : 5, 0, row == 1 ? 18 : 5, 0);
        panel.add(component, g);
    }

    private JLabel fieldLabel(String value) {
        JLabel label = new JLabel(value);
        label.setForeground(NAVY);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        return label;
    }

    private void styleField(JTextField field, String placeholder) {
        field.setToolTipText(placeholder);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(NAVY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 223, 231)),
                new EmptyBorder(10, 12, 10, 12)));
    }

    private void connect() {
        String username = usernameField.getText().trim();
        String host = hostField.getText().trim();
        final int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            showValidationError("Enter a valid server port.");
            return;
        }
        if (username.isEmpty() || username.length() > 40
                || username.contains(":") || username.contains("|")
                || username.contains(";")
                || username.chars().anyMatch(Character::isISOControl)) {
            showValidationError("Enter a username of 1–40 characters without protocol separators.");
            return;
        }
        if (host.isEmpty() || port < 1 || port > 65535) {
            showValidationError("Enter a valid server address and port (1–65535).");
            return;
        }

        connectButton.setEnabled(false);
        statusLabel.setText("Connecting to " + host + ":" + port + " ...");

        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                Socket socket = new Socket();
                try {
                    socket.connect(new InetSocketAddress(host, port), 5000);
                    socket.setSoTimeout(5000);
                    BufferedReader in = new BufferedReader(new InputStreamReader(
                            socket.getInputStream(), StandardCharsets.UTF_8));
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true,
                            StandardCharsets.UTF_8);
                    out.println("CONNECT:" + username);
                    String response = in.readLine();
                    if (!"STATUS:CONNECTED_SUCCESS".equals(response)) {
                        socket.close();
                        return new Object[]{response, null, null, null, null};
                    }
                    String stockLine = in.readLine();
                    if (stockLine == null || !stockLine.startsWith("STOCK:")) {
                        throw new java.io.IOException("The server did not return inventory data.");
                    }
                    socket.setSoTimeout(0);
                    return new Object[]{response, socket, in, out, stockLine};
                } catch (Exception ex) {
                    try { socket.close(); } catch (Exception ignored) { }
                    throw ex;
                }
            }

            @Override
            protected void done() {
                connectButton.setEnabled(true);
                try {
                    Object[] result = get();
                    if (!"STATUS:CONNECTED_SUCCESS".equals(result[0])) {
                        statusLabel.setText("Connection was rejected. Try a different username.");
                        JOptionPane.showMessageDialog(ConnectFrame.this,
                                "This username is already in use or was rejected by the server.",
                                "Unable to connect", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    List<Item> stock = Inventory.parseProtocolString((String) result[4]);
                    ProfessionalBrowseFrame store = new ProfessionalBrowseFrame(
                            (Socket) result[1], (BufferedReader) result[2],
                            (PrintWriter) result[3], stock, username);
                    store.setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    statusLabel.setText("Could not connect. Check the server address and try again.");
                    JOptionPane.showMessageDialog(ConnectFrame.this,
                            "Unable to connect to the FixIT server: " + ex.getMessage(),
                            "Connection error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Check your details",
                JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Use the platform default look and feel.
        }
        java.awt.EventQueue.invokeLater(() -> new ConnectFrame().setVisible(true));
    }
}
