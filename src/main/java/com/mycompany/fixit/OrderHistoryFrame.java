package com.mycompany.fixit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.ListSelectionModel;

/** Refined order history with readable order cards and a live detail view. */
public class OrderHistoryFrame extends JFrame {
    private static final Color NAVY = new Color(36, 52, 71);
    private static final Color GOLD = new Color(245, 166, 35);
    private static final Color CANVAS = new Color(241, 244, 247);
    private static final Color MUTED = new Color(111, 125, 139);
    private static final Color LINE = new Color(225, 231, 237);
    private static final Color GREEN = new Color(49, 132, 99);
    private static final Color RED = new Color(174, 76, 76);

    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> orderList = new JList<>(model);
    private List<Order> orders = new ArrayList<>();
    private final java.io.PrintWriter out;
    private final String username;
    private final JLabel statusLabel = new JLabel("Your recent orders appear here.");
    private final JLabel detailEyebrow = new JLabel("ORDER DETAILS");
    private final JLabel detailTitle = new JLabel("Select an order");
    private final JLabel detailMeta = new JLabel("Choose an order to see its items and status.");
    private final JLabel detailStatus = new JLabel(" ");
    private final JLabel detailLines = new JLabel(" ");
    private final JLabel detailTotal = new JLabel(" ");
    private final JButton cancelButton = new JButton("Request cancellation");

    public OrderHistoryFrame(List<Order> orders, java.io.PrintWriter out, String username) {
        super("FixIT | Order History");
        this.orders = new ArrayList<>(orders);
        this.out = out;
        this.username = username;
        buildInterface();
        rebuildModel();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(790, 520));
        setSize(940, 620);
        setLocationRelativeTo(null);
    }

    /** Kept for standalone preview from an IDE. */
    public OrderHistoryFrame() {
        this(new ArrayList<>(), null, null);
    }

    private void buildInterface() {
        getContentPane().setBackground(CANVAS);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout(0, 7));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(23, 28, 22, 28));
        JLabel eyebrow = new JLabel("FIXIT  /  ACCOUNT");
        eyebrow.setForeground(GOLD);
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 9));
        JLabel title = new JLabel("Order history");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel subtitle = new JLabel("Every order, clearly tracked in one place.");
        subtitle.setForeground(new Color(207, 218, 228));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JPanel headings = new JPanel(new GridLayout(0, 1, 0, 5));
        headings.setOpaque(false);
        headings.add(eyebrow);
        headings.add(title);
        headings.add(subtitle);
        header.add(headings, BorderLayout.WEST);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(22, 24, 17, 24));

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        JPanel listHeading = new JPanel(new BorderLayout());
        listHeading.setOpaque(false);
        JLabel recent = new JLabel("Recent orders");
        recent.setForeground(NAVY);
        recent.setFont(new Font("SansSerif", Font.BOLD, 17));
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        listHeading.add(recent, BorderLayout.WEST);
        listHeading.add(statusLabel, BorderLayout.EAST);

        orderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderList.setFont(new Font("SansSerif", Font.PLAIN, 12));
        orderList.setForeground(NAVY);
        orderList.setFixedCellHeight(78);
        orderList.setSelectionBackground(new Color(255, 244, 222));
        orderList.setSelectionForeground(NAVY);
        orderList.setCellRenderer(new OrderCellRenderer());
        JScrollPane listScroll = new JScrollPane(orderList);
        listScroll.setBorder(BorderFactory.createLineBorder(LINE));
        listScroll.getViewport().setBackground(Color.WHITE);
        left.add(listHeading, BorderLayout.NORTH);
        left.add(listScroll, BorderLayout.CENTER);

        JPanel detail = new JPanel(new BorderLayout(0, 16));
        detail.setBackground(Color.WHITE);
        detail.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(21, 21, 20, 21)));
        detail.setPreferredSize(new Dimension(330, 0));

        JPanel detailHead = new JPanel(new GridLayout(0, 1, 0, 8));
        detailHead.setOpaque(false);
        detailEyebrow.setForeground(GOLD.darker());
        detailEyebrow.setFont(new Font("SansSerif", Font.BOLD, 9));
        detailTitle.setForeground(NAVY);
        detailTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        detailMeta.setForeground(MUTED);
        detailMeta.setFont(new Font("SansSerif", Font.PLAIN, 10));
        detailStatus.setFont(new Font("SansSerif", Font.BOLD, 10));
        detailHead.add(detailEyebrow);
        detailHead.add(detailTitle);
        detailHead.add(detailMeta);
        detailHead.add(detailStatus);

        JPanel detailMiddle = new JPanel(new BorderLayout(0, 12));
        detailMiddle.setOpaque(false);
        JLabel itemsCaption = new JLabel("ITEMS IN THIS ORDER");
        itemsCaption.setForeground(MUTED);
        itemsCaption.setFont(new Font("SansSerif", Font.BOLD, 9));
        detailLines.setVerticalAlignment(SwingConstants.TOP);
        detailLines.setForeground(NAVY);
        detailLines.setFont(new Font("SansSerif", Font.PLAIN, 11));
        detailLines.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        detailMiddle.add(itemsCaption, BorderLayout.NORTH);
        detailMiddle.add(detailLines, BorderLayout.CENTER);

        JPanel detailBottom = new JPanel(new BorderLayout(0, 12));
        detailBottom.setOpaque(false);
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setOpaque(false);
        JLabel totalCaption = new JLabel("ORDER TOTAL");
        totalCaption.setForeground(MUTED);
        totalCaption.setFont(new Font("SansSerif", Font.BOLD, 9));
        detailTotal.setForeground(NAVY);
        detailTotal.setFont(new Font("SansSerif", Font.BOLD, 21));
        totalPanel.add(totalCaption, BorderLayout.NORTH);
        totalPanel.add(detailTotal, BorderLayout.SOUTH);
        cancelButton.setBackground(GOLD);
        cancelButton.setForeground(NAVY);
        cancelButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        cancelButton.setFocusPainted(false);
        cancelButton.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        detailBottom.add(totalPanel, BorderLayout.NORTH);
        detailBottom.add(cancelButton, BorderLayout.SOUTH);

        detail.add(detailHead, BorderLayout.NORTH);
        detail.add(detailMiddle, BorderLayout.CENTER);
        detail.add(detailBottom, BorderLayout.SOUTH);

        body.add(left, BorderLayout.CENTER);
        body.add(detail, BorderLayout.EAST);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(CANVAS);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 25, 16, 25));
        JLabel hint = new JLabel("Cancellation is available only for confirmed orders.");
        hint.setForeground(MUTED);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 10));
        JButton close = new JButton("Close");
        close.setBackground(new Color(246, 248, 250));
        close.setForeground(NAVY);
        close.setFont(new Font("SansSerif", Font.BOLD, 10));
        close.setFocusPainted(false);
        close.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(9, 15, 9, 15)));
        close.addActionListener(e -> dispose());
        footer.add(hint, BorderLayout.WEST);
        footer.add(close, BorderLayout.EAST);

        orderList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelectedOrder();
        });
        cancelButton.addActionListener(e -> requestCancellation());
        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        showNoSelection();
    }

    private void rebuildModel() {
        String selectedId = null;
        int oldIndex = orderList.getSelectedIndex();
        if (oldIndex >= 0 && oldIndex < orders.size()) selectedId = orders.get(oldIndex).getOrderId();
        model.clear();
        for (int i = 0; i < orders.size(); i++) model.addElement("ORDER " + (i + 1));
        statusLabel.setText(orders.size() + (orders.size() == 1 ? " order" : " orders"));
        if (selectedId != null) {
            for (int i = 0; i < orders.size(); i++) {
                if (selectedId.equals(orders.get(i).getOrderId())) {
                    orderList.setSelectedIndex(i);
                    return;
                }
            }
        }
        if (!orders.isEmpty()) orderList.setSelectedIndex(0);
        else showNoSelection();
    }

    private void showNoSelection() {
        detailTitle.setText(orders.isEmpty() ? "No orders yet" : "Select an order");
        detailMeta.setText(orders.isEmpty()
                ? "Your confirmed orders will appear here."
                : "Choose an order to see its items and status.");
        detailStatus.setText(" ");
        detailLines.setText("<html><div style='width:245px;color:#6f7d8b'>When you place an order, its products and details will be shown here.</div></html>");
        detailTotal.setText("—");
        cancelButton.setEnabled(false);
    }

    private void showSelectedOrder() {
        int index = orderList.getSelectedIndex();
        if (index < 0 || index >= orders.size()) {
            showNoSelection();
            return;
        }
        Order order = orders.get(index);
        detailTitle.setText("Order details");
        detailMeta.setText("<html><div style='width:260px'>ID: " + escape(order.getOrderId())
                + "<br>" + escape(order.getFormattedTimestamp()) + "</div></html>");
        String status = order.getStatus() == null ? "UNKNOWN" : order.getStatus().toUpperCase(java.util.Locale.ROOT);
        detailStatus.setText("●  " + status);
        detailStatus.setForeground("CONFIRMED".equals(status) ? GREEN : MUTED);

        StringBuilder lines = new StringBuilder("<html><div style='width:255px;line-height:1.8'>");
        for (Order.Line line : order.getLines()) {
            lines.append("<b>").append(escape(line.getName())).append("</b><br>")
                    .append(line.getQty()).append(" × ")
                    .append(String.format(java.util.Locale.ROOT, "%.2f SAR", line.getUnitPrice()))
                    .append(" <span style='color:#6f7d8b'>· ")
                    .append(String.format(java.util.Locale.ROOT, "%.2f SAR", line.getSubtotal()))
                    .append("</span><br><br>");
        }
        lines.append("</div></html>");
        detailLines.setText(lines.toString());
        detailTotal.setText(String.format(java.util.Locale.ROOT, "%.2f SAR", order.getTotal()));
        cancelButton.setEnabled("CONFIRMED".equals(status) && out != null && username != null);
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    private void requestCancellation() {
        int index = orderList.getSelectedIndex();
        if (index < 0 || index >= orders.size()) {
            statusLabel.setText("Select an order to continue.");
            return;
        }
        if (out == null || username == null) {
            statusLabel.setText("Not connected to the FixIT server.");
            return;
        }
        Order selected = orders.get(index);
        if (!"CONFIRMED".equalsIgnoreCase(selected.getStatus())) {
            statusLabel.setText("Only confirmed orders can be cancelled.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Send a cancellation request for order " + selected.getOrderId() + "?",
                "Confirm cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;

        cancelButton.setEnabled(false);
        statusLabel.setText("Sending cancellation request...");
        new javax.swing.SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() {
                synchronized (out) {
                    out.println("CANCEL:" + username + "|" + selected.getOrderId());
                    return !out.checkError();
                }
            }
            @Override protected void done() {
                try {
                    if (get()) statusLabel.setText("Request sent. Waiting for server confirmation...");
                    else {
                        statusLabel.setText("Could not send the request. Check your connection.");
                        showSelectedOrder();
                    }
                } catch (Exception ex) {
                    statusLabel.setText("Could not send the request. Please try again.");
                    showSelectedOrder();
                }
            }
        }.execute();
    }

    public void refreshFromServer(List<Order> freshOrders) {
        SwingUtilities.invokeLater(() -> {
            this.orders = new ArrayList<>(freshOrders);
            rebuildModel();
        });
    }

    private final class OrderCellRenderer extends DefaultListCellRenderer {
        @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            JPanel card = new JPanel(new BorderLayout(0, 7));
            card.setOpaque(true);
            card.setBackground(isSelected ? new Color(255, 247, 231) : Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                    BorderFactory.createEmptyBorder(12, 14, 10, 14)));
            if (index < 0 || index >= orders.size()) return card;
            Order order = orders.get(index);
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel name = new JLabel("Order " + (index + 1));
            name.setForeground(NAVY);
            name.setFont(new Font("SansSerif", Font.BOLD, 12));
            JLabel status = new JLabel(order.getStatus() == null ? "UNKNOWN"
                    : order.getStatus().toUpperCase(java.util.Locale.ROOT));
            status.setForeground("CONFIRMED".equalsIgnoreCase(order.getStatus()) ? GREEN : MUTED);
            status.setFont(new Font("SansSerif", Font.BOLD, 9));
            top.add(name, BorderLayout.WEST);
            top.add(status, BorderLayout.EAST);
            JLabel meta = new JLabel(order.getFormattedTimestamp() + "   ·   "
                    + String.format(java.util.Locale.ROOT, "%.2f SAR", order.getTotal()));
            meta.setForeground(MUTED);
            meta.setFont(new Font("SansSerif", Font.PLAIN, 10));
            JLabel id = new JLabel(order.getOrderId());
            id.setForeground(new Color(142, 153, 164));
            id.setFont(new Font("SansSerif", Font.PLAIN, 9));
            JPanel bottom = new JPanel(new GridLayout(0, 1, 0, 3));
            bottom.setOpaque(false);
            bottom.add(meta);
            bottom.add(id);
            card.add(top, BorderLayout.NORTH);
            card.add(bottom, BorderLayout.CENTER);
            return card;
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new OrderHistoryFrame().setVisible(true));
    }
}
