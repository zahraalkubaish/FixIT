package com.mycompany.fixit;

import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Premium FixIT welcome and server connection experience. */
public class ConnectFrame extends JFrame {
    private static final Color NAVY = new Color(29, 43, 59);
    private static final Color NAVY_2 = new Color(42, 61, 81);
    private static final Color GOLD = new Color(245, 174, 55);
    private static final Color CANVAS = new Color(246, 247, 249);
    private static final Color TEXT = new Color(39, 52, 67);
    private static final Color MUTED = new Color(125, 137, 150);

    private final JTextField usernameField = new JTextField();
    private final JTextField hostField = new JTextField(System.getProperty(
            "fixit.server.host",
            System.getenv().getOrDefault("FIXIT_SERVER_HOST", "127.0.0.1")));
    private final JTextField portField = new JTextField(
            String.valueOf(Integer.getInteger("fixit.server.port", 2355)));
    private final JButton connectButton = new JButton("Enter FixIT  →");
    private final JLabel statusLabel = new JLabel("Your workspace is one connection away.");

    public ConnectFrame() {
        super("FixIT | Welcome");
        // Set orientation before creating layout managers and child components.
        setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        buildInterface();
        applyComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(940, 640));
        setSize(1080, 700);
        setLocationRelativeTo(null);
    }

    private void buildInterface() {
        getContentPane().setBackground(CANVAS);
        setLayout(new BorderLayout());
        JPanel shell = new JPanel(new GridLayout(1, 2, 0, 0));
        shell.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        shell.setBackground(CANVAS);
        shell.add(buildBrandSide());
        shell.add(buildConnectionSide());
        add(shell, BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JComponent buildBrandSide() {
        BrandPanel hero = new BrandPanel();
        hero.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(54, 52, 42, 48));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.setOpaque(false);
        JLabel mark = new JLabel("F", SwingConstants.CENTER);
        mark.setOpaque(true);
        mark.setBackground(GOLD);
        mark.setForeground(NAVY);
        mark.setFont(new Font("SansSerif", Font.BOLD, 22));
        mark.setPreferredSize(new Dimension(46, 46));
        JLabel word = new JLabel("  FixIT");
        word.setForeground(Color.WHITE);
        word.setFont(new Font("SansSerif", Font.BOLD, 27));
        brand.add(mark);
        brand.add(word);
        brand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel eyebrow = new JLabel("THE REPAIR SUPPLY EXPERIENCE");
        eyebrow.setForeground(GOLD);
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 10));
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel headline = new JLabel("<html>Tools for every<br>challenge.</html>");
        headline.setForeground(Color.WHITE);
        headline.setFont(new Font("SansSerif", Font.BOLD, 42));
        headline.setAlignmentX(LEFT_ALIGNMENT);

        JLabel description = new JLabel("<html><div style='width:340px'>Discover the components, repair essentials, and networking tools that keep technology moving.</div></html>");
        description.setForeground(new Color(206, 216, 225));
        description.setFont(new Font("SansSerif", Font.PLAIN, 14));
        description.setAlignmentX(LEFT_ALIGNMENT);

        JPanel feature = new JPanel();
        feature.setOpaque(false);
        feature.setLayout(new BoxLayout(feature, BoxLayout.Y_AXIS));
        feature.setAlignmentX(LEFT_ALIGNMENT);
        feature.add(featureLine("01", "Explore a curated tool collection"));
        feature.add(Box.createVerticalStrut(15));
        feature.add(featureLine("02", "Keep your cart and stock in sync"));
        feature.add(Box.createVerticalStrut(15));
        feature.add(featureLine("03", "Manage orders in one place"));

        hero.add(brand);
        hero.add(Box.createVerticalGlue());
        hero.add(eyebrow);
        hero.add(Box.createVerticalStrut(17));
        hero.add(headline);
        hero.add(Box.createVerticalStrut(14));
        hero.add(description);
        hero.add(Box.createVerticalStrut(42));
        hero.add(feature);
        hero.add(Box.createVerticalGlue());

        JLabel signature = new JLabel("FIXIT  /  SMART TOOLS. SEAMLESS SUPPORT.");
        signature.setForeground(new Color(155, 172, 187));
        signature.setFont(new Font("SansSerif", Font.BOLD, 9));
        signature.setAlignmentX(LEFT_ALIGNMENT);
        hero.add(signature);
        return hero;
    }

    private JPanel featureLine(String number, String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        JLabel n = new JLabel(number);
        n.setForeground(GOLD);
        n.setFont(new Font("SansSerif", Font.BOLD, 10));
        n.setPreferredSize(new Dimension(34, 18));
        JLabel label = new JLabel(text);
        label.setForeground(new Color(226, 232, 238));
        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
        row.add(n);
        row.add(label);
        return row;
    }

    private JComponent buildConnectionSide() {
        JPanel area = new JPanel(new GridBagLayout());
        area.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        area.setBackground(CANVAS);
        area.setBorder(new EmptyBorder(20, 16, 20, 16));

        RoundedPanel card = new RoundedPanel();
        card.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        // 430px outer card - 60px horizontal padding = 370px usable form width.
        card.setBorder(new EmptyBorder(30, 30, 28, 30));
        card.setPreferredSize(new Dimension(430, 520));
        card.setMinimumSize(new Dimension(360, 500));

        JLabel overline = new JLabel("WELCOME TO FIXIT");
        overline.setForeground(new Color(184, 130, 34));
        overline.setFont(new Font("SansSerif", Font.BOLD, 9));
        overline.setHorizontalAlignment(SwingConstants.CENTER);
        overline.setAlignmentX(CENTER_ALIGNMENT);
        overline.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        // Keep the heading as plain text so Swing does not clip its HTML view.
        JLabel title = new JLabel("Let's get you connected.", SwingConstants.CENTER);
        title.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setPreferredSize(new Dimension(370, 46));
        title.setMinimumSize(new Dimension(370, 46));
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        // Give the two-line instruction enough vertical room to render in full.
        JLabel sub = new JLabel("<html><div style='text-align:center'>Enter your display name<br>and server details to open the store.</div></html>");
        sub.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        sub.setForeground(MUTED);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        sub.setPreferredSize(new Dimension(370, 50));
        sub.setMinimumSize(new Dimension(370, 50));
        sub.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        card.add(overline);
        card.add(Box.createVerticalStrut(10));
        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(sub);
        card.add(Box.createVerticalStrut(30));
        JLabel displayNameLabel = fieldLabel("DISPLAY NAME");
        displayNameLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        card.add(displayNameLabel);
        card.add(Box.createVerticalStrut(7));
        styleField(usernameField, "e.g. Zahra");
        usernameField.setAlignmentX(LEFT_ALIGNMENT);
        card.add(usernameField);
        card.add(Box.createVerticalStrut(20));

        JLabel serverLabel = fieldLabel("SERVER CONNECTION");
        serverLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        card.add(serverLabel);
        card.add(Box.createVerticalStrut(8));

        JPanel serverRow = new JPanel(new GridLayout(1, 2, 10, 0));
        serverRow.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        serverRow.setOpaque(false);
        JPanel hostGroup = new JPanel();
        hostGroup.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        hostGroup.setOpaque(false);
        hostGroup.setLayout(new BoxLayout(hostGroup, BoxLayout.Y_AXIS));
        hostGroup.add(smallLabel("HOST / IP ADDRESS"));
        hostGroup.add(Box.createVerticalStrut(6));
        styleField(hostField, "127.0.0.1");
        hostGroup.add(hostField);
        JPanel portGroup = new JPanel();
        portGroup.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        portGroup.setOpaque(false);
        portGroup.setLayout(new BoxLayout(portGroup, BoxLayout.Y_AXIS));
        portGroup.add(smallLabel("PORT"));
        portGroup.add(Box.createVerticalStrut(6));
        styleField(portField, "2355");
        portGroup.add(portField);
        serverRow.add(hostGroup);
        serverRow.add(portGroup);
        serverRow.setAlignmentX(LEFT_ALIGNMENT);
        serverRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        card.add(serverRow);
        card.add(Box.createVerticalStrut(26));

        connectButton.setAlignmentX(LEFT_ALIGNMENT);
        connectButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        connectButton.setPreferredSize(new Dimension(340, 48));
        connectButton.setBackground(GOLD);
        connectButton.setForeground(NAVY);
        connectButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        connectButton.setFocusPainted(false);
        connectButton.setBorder(new EmptyBorder(13, 16, 13, 16));
        connectButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        connectButton.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { connectButton.setBackground(new Color(255, 190, 82)); }
            @Override public void mouseExited(MouseEvent e) { connectButton.setBackground(GOLD); }
        });
        connectButton.addActionListener(e -> connect());
        card.add(connectButton);
        card.add(Box.createVerticalStrut(13));

        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(statusLabel);
        card.add(Box.createVerticalGlue());

        JLabel note = new JLabel("●  Project server connection");
        note.setForeground(new Color(151, 160, 169));
        note.setFont(new Font("SansSerif", Font.PLAIN, 9));
        note.setAlignmentX(LEFT_ALIGNMENT);
        card.add(note);

        area.add(card);
        return area;
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(CANVAS);
        footer.setBorder(new EmptyBorder(0, 26, 14, 26));
        JLabel left = new JLabel("FIXIT  •  SMART TOOLS. SEAMLESS SUPPORT.");
        left.setForeground(new Color(151, 160, 169));
        left.setFont(new Font("SansSerif", Font.BOLD, 8));
        JLabel right = new JLabel("DESKTOP EXPERIENCE  /  2026");
        right.setForeground(new Color(151, 160, 169));
        right.setFont(new Font("SansSerif", Font.BOLD, 8));
        footer.add(left, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    private JLabel fieldLabel(String value) {
        JLabel label = new JLabel(value);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 9));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JLabel smallLabel(String value) {
        JLabel label = new JLabel(value);
        label.setForeground(MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 8));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void styleField(JTextField field, String placeholder) {
        field.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        field.setToolTipText(placeholder);
        field.setFont(new Font("SansSerif", Font.PLAIN, 12));
        field.setForeground(TEXT);
        field.setCaretColor(NAVY);
        field.setBackground(new Color(249, 250, 251));
        field.setPreferredSize(new Dimension(100, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 229, 234)),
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
            showValidationError("Enter a display name of 1–40 characters without protocol separators.");
            return;
        }
        if (host.isEmpty() || port < 1 || port > 65535) {
            showValidationError("Enter a valid server address and port (1–65535).");
            return;
        }

        connectButton.setEnabled(false);
        connectButton.setText("Connecting...");
        statusLabel.setForeground(new Color(184, 130, 34));
        statusLabel.setText("Connecting securely to " + host + ":" + port + " ...");

        new SwingWorker<Object[], Void>() {
            @Override protected Object[] doInBackground() throws Exception {
                Socket socket = new Socket();
                try {
                    socket.connect(new InetSocketAddress(host, port), 5000);
                    socket.setSoTimeout(5000);
                    BufferedReader in = new BufferedReader(new InputStreamReader(
                            socket.getInputStream(), StandardCharsets.UTF_8));
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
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

            @Override protected void done() {
                connectButton.setEnabled(true);
                connectButton.setText("Enter FixIT  →");
                try {
                    Object[] result = get();
                    if (!"STATUS:CONNECTED_SUCCESS".equals(result[0])) {
                        statusLabel.setForeground(new Color(185, 78, 78));
                        statusLabel.setText("That display name is already in use. Try another.");
                        return;
                    }
                    List<Item> stock = Inventory.parseProtocolString((String) result[4]);
                    ProfessionalBrowseFrame store = new ProfessionalBrowseFrame(
                            (Socket) result[1], (BufferedReader) result[2],
                            (PrintWriter) result[3], stock, username);
                    store.setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    statusLabel.setForeground(new Color(185, 78, 78));
                    statusLabel.setText("Unable to connect. Check the server and try again.");
                    JOptionPane.showMessageDialog(ConnectFrame.this,
                            "Unable to connect to the FixIT server: " + ex.getMessage(),
                            "Connection error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void showValidationError(String message) {
        statusLabel.setForeground(new Color(185, 78, 78));
        statusLabel.setText(message);
    }

    private static final class BrandPanel extends JPanel {
        BrandPanel() { setOpaque(false); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, NAVY, getWidth(), getHeight(), NAVY_2));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(255, 255, 255, 12));
            for (int i = 0; i < 6; i++) {
                int d = 110 + i * 48;
                g.drawOval(getWidth() - 190 - i * 20, getHeight() / 2 - d / 2, d, d);
            }
            g.setColor(new Color(245, 174, 55, 22));
            g.fillOval(getWidth() - 220, getHeight() - 210, 170, 170);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class RoundedPanel extends JPanel {
        RoundedPanel() { setOpaque(false); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(24, 39, 54, 18));
            g.fillRoundRect(2, 7, getWidth() - 5, getHeight() - 10, 24, 24);
            g.setColor(getBackground());
            g.fillRoundRect(1, 1, getWidth() - 5, getHeight() - 10, 24, 24);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) { }
        java.awt.EventQueue.invokeLater(() -> new ConnectFrame().setVisible(true));
    }
}
