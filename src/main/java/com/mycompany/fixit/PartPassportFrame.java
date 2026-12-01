package com.mycompany.fixit;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.io.PrintWriter;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.util.prefs.Preferences;

/** Client UI for batch management, testing, repair linking, and QR passport access. */
public final class PartPassportFrame extends JFrame {
    private static final java.awt.Color NAVY = new java.awt.Color(36, 52, 71);
    private static final Preferences PREFS = Preferences.userNodeForPackage(PartPassportFrame.class);
    private static final String LAN_HOST_KEY = "partPassport.lanHost";
    private final PrintWriter out;
    private final String defaultHost;
    private final int passportPort;
    private final JTextField hostField;
    private final DefaultListModel<BatchRow> model = new DefaultListModel<>();
    private final JList<BatchRow> batchList = new JList<>(model);

    public PartPassportFrame(PrintWriter out, String host, int port) {
        super("FixIT | Part Passport");
        this.out = out;
        this.defaultHost = host == null || host.isBlank() ? "127.0.0.1" : host;
        this.passportPort = port;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(760, 560));
        setSize(900, 650);
        setLocationRelativeTo(null);
        hostField = new JTextField(PREFS.get(LAN_HOST_KEY, this.defaultHost), 18);
        hostField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void save() {
                String value = hostField.getText().trim();
                if (!value.isEmpty()) PREFS.put(LAN_HOST_KEY, value);
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { save(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { save(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { save(); }
        });
        hostField.setToolTipText("Enter the computer's Wi-Fi IPv4 address so a phone on the same network can open the passport.");
        build(port);
    }

    private void build(int port) {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(new java.awt.Color(246, 247, 249));
        root.setBorder(new EmptyBorder(22, 24, 22, 24));
        JLabel title = new JLabel("Part Passport");
        title.setForeground(NAVY);
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, 27f));
        JLabel subtitle = new JLabel("Trace each repair part by batch, source, quality, tests, and warranty.");
        subtitle.setForeground(new java.awt.Color(102, 116, 130));
        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 5));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);
        JLabel demoNote = new JLabel("Academic demo controls • batch changes are recorded in the audit log");
        demoNote.setForeground(new java.awt.Color(150, 95, 25));
        heading.add(demoNote);
        JPanel host = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        host.setOpaque(false);
        host.add(new JLabel("Server LAN address for QR:"));
        host.add(hostField);
        host.add(new JLabel("HTTP port " + port));
        heading.add(host);
        JLabel lanHint = new JLabel("Phone scanning: enter this computer's Wi-Fi IPv4 address (not localhost); keep both devices on the same Wi-Fi.");
        lanHint.setForeground(new java.awt.Color(102, 116, 130));
        lanHint.setFont(lanHint.getFont().deriveFont(java.awt.Font.PLAIN, 11f));
        heading.add(lanHint);
        root.add(heading, BorderLayout.NORTH);

        batchList.setFont(batchList.getFont().deriveFont(13f));
        batchList.setFixedCellHeight(54);
        batchList.setBorder(new EmptyBorder(8, 8, 8, 8));
        root.add(new JScrollPane(batchList), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(2, 4, 8, 8));
        actions.setOpaque(false);
        JButton refresh = button("Refresh");
        refresh.addActionListener(e -> requestBatches());
        JButton create = button("Create batch");
        create.addActionListener(e -> createBatch());
        JButton test = button("Record test");
        test.addActionListener(e -> addTest());
        JButton viewTests = button("View tests");
        viewTests.addActionListener(e -> viewTests());
        JButton passport = button("View QR passport");
        passport.addActionListener(e -> requestPassport());
        JButton repair = button("Link to repair");
        repair.addActionListener(e -> linkRepair());
        JButton block = button("Block batch");
        block.addActionListener(e -> blockBatch());
        JButton history = button("My repair history");
        history.addActionListener(e -> send("PART_REPAIR_HISTORY"));
        actions.add(refresh); actions.add(create); actions.add(test); actions.add(viewTests);
        actions.add(passport); actions.add(repair); actions.add(block); actions.add(history);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setBackground(NAVY);
        b.setForeground(java.awt.Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(NAVY),
                new EmptyBorder(9, 13, 9, 13)));
        return b;
    }

    /** Request the initial batch snapshot after this frame is registered with its owner. */
    public void loadBatches() { requestBatches(); }

    private void requestBatches() { send("PART_BATCH_LIST"); }
    private void send(String line) { synchronized (out) { out.println(line); } }

    private void createBatch() {
        JTextField code = new JTextField();
        JTextField product = new JTextField();
        JTextField supplier = new JTextField();
        JComboBox<PartBatch.SourceType> source = new JComboBox<>(PartBatch.SourceType.values());
        JComboBox<PartBatch.QualityTier> quality = new JComboBox<>(PartBatch.QualityTier.values());
        JTextField evidence = new JTextField();
        JTextField warranty = new JTextField("30");
        JPanel form = form(new String[]{"Batch code", "Product name", "Supplier", "Source type",
                "Quality grade", "Source evidence reference", "Warranty (days)"},
                new java.awt.Component[]{code, product, supplier, source, quality, evidence, warranty});
        if (JOptionPane.showConfirmDialog(this, form, "Create part batch",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            int days = Integer.parseInt(warranty.getText().trim());
            if (days < 0 || days > 3650 || code.getText().isBlank() || product.getText().isBlank())
                throw new IllegalArgumentException();
            send("PART_BATCH_CREATE:" + join(code.getText(), product.getText(), supplier.getText(),
                    source.getSelectedItem().toString(), quality.getSelectedItem().toString(),
                    evidence.getText(), String.valueOf(days)));
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Enter a batch code, product name, and valid warranty duration.",
                    "Invalid batch", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addTest() {
        BatchRow row = selected();
        if (row == null) return;
        JTextField type = new JTextField("Visual inspection");
        JTextField expected = new JTextField();
        JTextField measured = new JTextField();
        JTextField unit = new JTextField();
        JComboBox<PartTest.Status> status = new JComboBox<>(PartTest.Status.values());
        JTextField notes = new JTextField();
        JPanel form = form(new String[]{"Test type", "Expected criteria", "Measured value (optional)",
                "Unit (optional)", "Result", "Notes"},
                new java.awt.Component[]{type, expected, measured, unit, status, notes});
        if (JOptionPane.showConfirmDialog(this, form, "Record batch test",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        send("PART_TEST_ADD:" + join(row.id, type.getText(), expected.getText(), measured.getText(),
                unit.getText(), status.getSelectedItem().toString(), notes.getText()));
    }

    private void requestPassport() {
        BatchRow row = selected();
        if (row != null) send("PART_PASSPORT_FOR_BATCH:" + Protocol.enc(row.id));
    }

    private void linkRepair() {
        BatchRow row = selected();
        if (row == null) return;
        JTextField ticket = new JTextField();
        JComboBox<PartTest.Status> status = new JComboBox<>(PartTest.Status.values());
        JTextField notes = new JTextField();
        JPanel form = form(new String[]{"Existing repair ticket ID", "Post-installation test", "Notes"},
                new java.awt.Component[]{ticket, status, notes});
        if (JOptionPane.showConfirmDialog(this, form, "Link batch to repair",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        send("PART_REPAIR_LINK:" + join(ticket.getText(), row.id, status.getSelectedItem().toString(), notes.getText()));
    }

    private void blockBatch() {
        BatchRow row = selected();
        if (row == null) return;
        if (row.blocked) {
            JOptionPane.showMessageDialog(this, "This batch is already blocked.");
            return;
        }
        JTextField reason = new JTextField();
        JPanel form = form(new String[]{"Reason for blocking / quarantine"}, new java.awt.Component[]{reason});
        if (JOptionPane.showConfirmDialog(this, form, "Block batch",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) return;
        if (reason.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Enter a reason so the audit trail explains why this batch was blocked.");
            return;
        }
        send("PART_BATCH_BLOCK:" + join(row.id, reason.getText()));
    }

    private void viewTests() {
        BatchRow row = selected();
        if (row != null) send("PART_TEST_LIST:" + Protocol.enc(row.id));
    }

    private void showTests(String body) {
        StringBuilder summary = new StringBuilder();
        if (body == null || body.isBlank()) summary.append("No tests recorded for this batch.");
        else {
            for (String record : body.split(";")) {
                String[] f = record.split("~", -1);
                if (f.length != 8) continue;
                try {
                    summary.append(Protocol.dec(f[0])).append(" — ").append(f[4]).append("\n")
                            .append("Expected: ").append(Protocol.dec(f[1])).append("\n")
                            .append("Measured: ").append(Protocol.dec(f[2])).append(" ")
                            .append(Protocol.dec(f[3])).append("\n")
                            .append("Tested by: ").append(Protocol.dec(f[5])).append("\n")
                            .append("Date: ").append(Protocol.dec(f[6])).append("\n")
                            .append("Notes: ").append(Protocol.dec(f[7])).append("\n\n");
                } catch (RuntimeException ignored) { }
            }
        }
        javax.swing.JTextArea area = new javax.swing.JTextArea(summary.toString(), 14, 48);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Batch test history", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRepairHistory(String body) {
        StringBuilder summary = new StringBuilder();
        if (body == null || body.isBlank()) summary.append("No linked repair records were found for your repair requests.");
        else {
            for (String record : body.split(";")) {
                String[] f = record.split("~", -1);
                if (f.length != 8) continue;
                try {
                    summary.append("Repair record ").append(Protocol.dec(f[0])).append("\n")
                            .append("Ticket: ").append(Protocol.dec(f[1])).append("\n")
                            .append("Part: ").append(Protocol.dec(f[3])).append(" (").append(Protocol.dec(f[2])).append(")\n")
                            .append("Installed: ").append(Protocol.dec(f[4])).append("\n")
                            .append("Post-install test: ").append(f[5]).append("\n")
                            .append("Warranty ends: ").append(Protocol.dec(f[6])).append("\n")
                            .append("Notes: ").append(Protocol.dec(f[7])).append("\n\n");
                } catch (RuntimeException ignored) { }
            }
        }
        javax.swing.JTextArea area = new javax.swing.JTextArea(summary.toString(), 14, 48);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "My repair history", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel form(String[] labels, java.awt.Component[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i])); panel.add(fields[i]);
        }
        return panel;
    }
    private String join(String... values) {
        return java.util.Arrays.stream(values).map(Protocol::enc).collect(java.util.stream.Collectors.joining("|"));
    }
    private BatchRow selected() {
        BatchRow row = batchList.getSelectedValue();
        if (row == null) JOptionPane.showMessageDialog(this, "Select a batch first.");
        return row;
    }

    public void onServerMessage(String line) {
        javax.swing.SwingUtilities.invokeLater(() -> processServerMessage(line));
    }

    private void processServerMessage(String line) {
        if (line.startsWith("PART_BATCHES:")) {
            String body = line.substring("PART_BATCHES:".length());
            java.util.Map<String, BatchRow> refreshed = new java.util.LinkedHashMap<>();
            for (String record : body.split(";")) {
                if (record.isBlank()) continue;
                String[] f = record.split("~", -1);
                if (f.length != 9) continue;
                try {
                    BatchRow row = new BatchRow(Protocol.dec(f[0]), Protocol.dec(f[1]), Protocol.dec(f[2]),
                            Protocol.dec(f[3]), f[4], f[5], Integer.parseInt(f[6]), Protocol.dec(f[7]), Boolean.parseBoolean(f[8]));
                    refreshed.putIfAbsent(row.id(), row);
                } catch (RuntimeException ignored) { }
            }
            // Never blank a populated list because a malformed or incomplete response arrived.
            if (!body.isBlank() && refreshed.isEmpty() && !model.isEmpty()) return;
            String selectedId = batchList.getSelectedValue() == null ? null : batchList.getSelectedValue().id();
            model.clear();
            for (BatchRow row : refreshed.values()) {
                model.addElement(row);
                if (row.id().equals(selectedId)) batchList.setSelectedValue(row, true);
            }
        } else if (line.startsWith("PART_REPAIR_HISTORY:")) {
            showRepairHistory(line.substring("PART_REPAIR_HISTORY:".length()));
        } else if (line.startsWith("PART_TEST_LIST:")) {
            showTests(line.substring("PART_TEST_LIST:".length()));
        } else if (line.startsWith("PART_PASSPORT_CODE:")) {
            showQr(Protocol.dec(line.substring("PART_PASSPORT_CODE:".length())));
        } else if (line.startsWith("PART_OK:")) {
            requestBatches();
            JOptionPane.showMessageDialog(this, line.substring("PART_OK:".length()).replace(':', ' '),
                    "Part Passport", JOptionPane.INFORMATION_MESSAGE);
        } else if (line.startsWith("PART_FAIL:")) {
            String reason = line.substring("PART_FAIL:".length());
            try { reason = Protocol.dec(reason); } catch (RuntimeException ignored) { }
            JOptionPane.showMessageDialog(this, reason, "Part Passport", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showQr(String code) {
        try {
            String host = hostField.getText().trim();
            if (host.isBlank()) host = defaultHost;
            String normalizedHost = host.toLowerCase(java.util.Locale.ROOT);
            if (normalizedHost.equals("localhost") || normalizedHost.equals("127.0.0.1")
                    || normalizedHost.equals("::1") || normalizedHost.equals("0:0:0:0:0:0:0:1")) {
                JOptionPane.showMessageDialog(this,
                        "The phone cannot open localhost on your computer. Replace it with your computer's Wi-Fi IPv4 address (for example, 192.168.1.20), then select the batch and request its QR again.",
                        "Set the server's Wi-Fi address", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (host.contains(":") && !host.startsWith("[")) host = "[" + host + "]";
            String url = "http://" + host + ":" + passportPort + "/passport/" + code;
            BitMatrix matrix = new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, 300, 300);
            BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
            JLabel instructions = new JLabel("<html><div style='text-align:center;width:320px'>Open your phone camera and point it at the QR code.<br>Both the phone and FixIT computer must be connected to the same Wi-Fi network.</div></html>");
            instructions.setBorder(new EmptyBorder(4, 4, 8, 4));
            JLabel qr = new JLabel(new ImageIcon(image));
            qr.setHorizontalAlignment(SwingConstants.CENTER);
            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.add(instructions, BorderLayout.NORTH);
            panel.add(qr, BorderLayout.CENTER);
            JTextField link = new JTextField(url);
            link.setEditable(false);
            link.setCaretPosition(0);
            panel.add(link, BorderLayout.SOUTH);
            JOptionPane.showMessageDialog(this, panel, "Scan to view Part Passport",
                    JOptionPane.PLAIN_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not generate QR code: " + ex.getMessage(),
                    "QR error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private record BatchRow(String id, String code, String product, String supplier, String source,
                            String quality, int warrantyDays, String publicCode, boolean blocked) {
        @Override public String toString() {
            return code + "  •  " + product + "  |  " + source + " / " + quality
                    + "  |  " + warrantyDays + " days warranty"
                    + (blocked ? "  |  BLOCKED" : "");
        }
    }
}