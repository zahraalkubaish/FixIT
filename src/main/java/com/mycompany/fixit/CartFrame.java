package com.mycompany.fixit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/** Polished cart window backed by the shared, thread-safe Cart model. */
public class CartFrame extends JFrame implements Cart.CartListener {
    private static final Color NAVY = new Color(36, 52, 71);
    private static final Color MUSTARD = new Color(245, 166, 35);
    private static final Color CANVAS = new Color(239, 243, 247);
    private static final Color MUTED = new Color(104, 119, 134);

    private final Cart cart;
    private final java.io.PrintWriter out;
    private final String username;
    private final OrderReplyCallback replyCallback;
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel totalLabel = new JLabel("Total: 0.00 SAR");
    private final JLabel noteLabel = new JLabel("Your cart is ready.");
    private final JButton orderButton = new JButton("Confirm order");

    public interface OrderReplyCallback {
        void onOrderOk(String orderId);
        void onOrderFail(String reason);
    }

    public CartFrame(Cart cart, java.io.PrintWriter out, String username,
                     OrderReplyCallback replyCallback) {
        super("FixIT | Shopping Cart");
        this.cart = cart;
        this.out = out;
        this.username = username;
        this.replyCallback = replyCallback;

        model = new DefaultTableModel(
                new Object[]{"Product", "Unit price", "Quantity", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        buildInterface();

        cart.addListener(this);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) {
                cart.removeListener(CartFrame.this);
            }
        });
        refresh();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(620, 430));
        setSize(720, 500);
        setLocationRelativeTo(null);
    }

    private void buildInterface() {
        setLayout(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel title = new JLabel("Your shopping cart");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel subtitle = new JLabel("Review quantities and confirm your order");
        subtitle.setForeground(new Color(207, 218, 228));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JPanel titles = new JPanel(new BorderLayout(0, 4));
        titles.setOpaque(false);
        titles.add(title, BorderLayout.NORTH);
        titles.add(subtitle, BorderLayout.SOUTH);
        header.add(titles, BorderLayout.CENTER);

        table.setRowHeight(34);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(NAVY);
        table.setSelectionBackground(new Color(255, 239, 207));
        table.setSelectionForeground(NAVY);
        table.setGridColor(new Color(228, 233, 238));
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(232, 238, 244));
        table.getTableHeader().setForeground(NAVY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(CANVAS);
        center.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(222, 229, 236)));
        center.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 8));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(222, 229, 236)),
                BorderFactory.createEmptyBorder(14, 20, 16, 20)));

        JPanel left = new JPanel(new BorderLayout(0, 5));
        left.setOpaque(false);
        totalLabel.setForeground(NAVY);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        noteLabel.setForeground(MUTED);
        noteLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        left.add(totalLabel, BorderLayout.NORTH);
        left.add(noteLabel, BorderLayout.SOUTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton removeButton = new JButton("Remove item");
        JButton closeButton = new JButton("Continue shopping");
        styleSecondary(removeButton);
        styleSecondary(closeButton);
        orderButton.setBackground(MUSTARD);
        orderButton.setForeground(NAVY);
        orderButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        orderButton.setFocusPainted(false);
        orderButton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        actions.add(removeButton);
        actions.add(closeButton);
        actions.add(orderButton);

        footer.add(left, BorderLayout.CENTER);
        footer.add(actions, BorderLayout.SOUTH);

        removeButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                cart.removeItem((String) model.getValueAt(row, 0));
            } else {
                noteLabel.setText("Select a product to remove it.");
            }
        });
        closeButton.addActionListener(e -> dispose());
        orderButton.addActionListener(e -> onOrderClicked());

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void styleSecondary(JButton button) {
        button.setBackground(new Color(242, 245, 248));
        button.setForeground(NAVY);
        button.setFont(new Font("SansSerif", Font.BOLD, 10));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
    }

    @Override
    public void cartChanged(String note) {
        SwingUtilities.invokeLater(() -> {
            refresh();
            if (note != null && !note.isBlank()) noteLabel.setText(note);
        });
    }

    private void refresh() {
        model.setRowCount(0);
        List<Cart.Line> lines = cart.getLines();
        for (Cart.Line line : lines) {
            model.addRow(new Object[]{
                line.getName(),
                String.format(java.util.Locale.ROOT, "%.2f SAR", line.getPrice()),
                line.getQuantity(),
                String.format(java.util.Locale.ROOT, "%.2f SAR", line.getSubtotal())
            });
        }
        totalLabel.setText(String.format(java.util.Locale.ROOT,
                "Total: %.2f SAR", cart.getTotal()));
        orderButton.setEnabled(!lines.isEmpty());
        if (lines.isEmpty()) {
            noteLabel.setText("Your cart is empty. Browse the catalog to add products.");
        }
    }

    private void onOrderClicked() {
        if (out == null || username == null) {
            noteLabel.setText("Not connected to the FixIT server.");
            return;
        }
        if (cart.isEmpty()) {
            noteLabel.setText("Add a product before confirming your order.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Confirm this order for " + String.format(java.util.Locale.ROOT,
                        "%.2f SAR", cart.getTotal()) + "?",
                "Confirm order", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        orderButton.setEnabled(false);
        noteLabel.setText("Sending your order to the server...");
        new javax.swing.SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                synchronized (out) {
                    out.println("ORDER:" + username + "|" + cart.toProtocol());
                    return !out.checkError();
                }
            }

            @Override
            protected void done() {
                try {
                    if (!get()) {
                        orderButton.setEnabled(true);
                        noteLabel.setText("Could not send the order. Check your connection.");
                    }
                } catch (Exception ex) {
                    orderButton.setEnabled(true);
                    noteLabel.setText("Could not send the order. Please try again.");
                }
            }
        }.execute();
    }

    public void onOrderOk(String orderId) {
        SwingUtilities.invokeLater(() -> {
            noteLabel.setText("Order confirmed: " + orderId);
            cart.clear();
            orderButton.setEnabled(false);
            if (replyCallback != null) replyCallback.onOrderOk(orderId);
            JOptionPane.showMessageDialog(this, "Your order has been confirmed.\n" + orderId,
                    "Order confirmed", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public void onOrderFail(String reason) {
        SwingUtilities.invokeLater(() -> {
            noteLabel.setText("Order could not be placed: " + reason);
            orderButton.setEnabled(true);
            if (replyCallback != null) replyCallback.onOrderFail(reason);
            JOptionPane.showMessageDialog(this,
                    "Your order could not be placed.\n" + reason,
                    "Order failed", JOptionPane.WARNING_MESSAGE);
        });
    }
}
