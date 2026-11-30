package com.mycompany.fixit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.ListSelectionModel;

/** Order history and owner-bound cancellation requests. */
public class OrderHistoryFrame extends JFrame {
    private static final Color NAVY = new Color(36, 52, 71);
    private static final Color MUSTARD = new Color(245, 166, 35);
    private static final Color MUTED = new Color(104, 119, 134);

    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> orderList = new JList<>(model);
    private List<Order> orders = new ArrayList<>();
    private final java.io.PrintWriter out;
    private final String username;
    private final JLabel statusLabel = new JLabel("Your recent orders appear here.");

    public OrderHistoryFrame(List<Order> orders, java.io.PrintWriter out, String username) {
        super("FixIT | Order History");
        this.orders = new ArrayList<>(orders);
        this.out = out;
        this.username = username;
        buildInterface();
        rebuildModel();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(620, 430));
        setSize(720, 500);
        setLocationRelativeTo(null);
    }

    /** Kept for standalone preview from an IDE. */
    public OrderHistoryFrame() {
        this(new ArrayList<>(), null, null);
    }

    private void buildInterface() {
        setLayout(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel title = new JLabel("Order history");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel subtitle = new JLabel("Review your orders and manage eligible cancellations");
        subtitle.setForeground(new Color(207, 218, 228));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JPanel headings = new JPanel(new BorderLayout(0, 4));
        headings.setOpaque(false);
        headings.add(title, BorderLayout.NORTH);
        headings.add(subtitle, BorderLayout.SOUTH);
        header.add(headings, BorderLayout.CENTER);

        orderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderList.setFont(new Font("SansSerif", Font.PLAIN, 12));
        orderList.setForeground(NAVY);
        orderList.setFixedCellHeight(42);
        orderList.setSelectionBackground(new Color(255, 239, 207));
        orderList.setSelectionForeground(NAVY);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(new Color(239, 243, 247));
        center.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        JScrollPane scroll = new JScrollPane(orderList);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(222, 229, 236)));
        center.add(scroll, BorderLayout.CENTER);
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        center.add(statusLabel, BorderLayout.SOUTH);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(222, 229, 236)),
                BorderFactory.createEmptyBorder(12, 20, 14, 20)));
        JButton cancel = new JButton("Cancel selected order");
        cancel.setBackground(MUSTARD);
        cancel.setForeground(NAVY);
        cancel.setFont(new Font("SansSerif", Font.BOLD, 11));
        cancel.setFocusPainted(false);
        cancel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JButton close = new JButton("Close");
        close.setBackground(new Color(242, 245, 248));
        close.setForeground(NAVY);
        close.setFont(new Font("SansSerif", Font.BOLD, 11));
        close.setFocusPainted(false);
        close.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(close);
        actions.add(cancel);
        footer.add(actions, BorderLayout.EAST);

        close.addActionListener(e -> dispose());
        cancel.addActionListener(e -> requestCancellation());

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void rebuildModel() {
        model.clear();
        for (Order order : orders) {
            model.addElement(order.toDisplayString());
        }
        if (orders.isEmpty()) {
            statusLabel.setText("No orders yet. Your confirmed orders will appear here.");
        } else {
            statusLabel.setText(orders.size() + (orders.size() == 1 ? " order" : " orders"));
        }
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
        if (!"CONFIRMED".equals(selected.getStatus())) {
            statusLabel.setText("Only confirmed orders can be cancelled.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel order " + selected.getOrderId() + "?",
                "Confirm cancellation", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        synchronized (out) {
            out.println("CANCEL:" + username + "|" + selected.getOrderId());
            if (out.checkError()) {
                statusLabel.setText("Could not send the cancellation request.");
                return;
            }
        }
        statusLabel.setText("Cancellation request sent. Waiting for server confirmation...");
    }

    public void refreshFromServer(List<Order> freshOrders) {
        SwingUtilities.invokeLater(() -> {
            this.orders = new ArrayList<>(freshOrders);
            rebuildModel();
        });
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new OrderHistoryFrame().setVisible(true));
    }
}
