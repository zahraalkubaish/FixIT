package com.mycompany.fixit;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.table.DefaultTableModel;

/**
 * Cart window (view). Subscribes to the Cart and redraws itself
 * whenever it changes, including changes from the socket thread.
 *
 * Usage from the browse screen's CART button:
 *     new CartFrame(cart).setVisible(true);
 */
public class CartFrame extends JFrame implements Cart.CartListener {

    private final Cart cart;
    private final java.io.PrintWriter out;
    private final String username;
    private final OrderReplyCallback replyCallback;
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel totalLabel = new JLabel("Total: 0.00 SAR");
    private final JLabel noteLabel = new JLabel(" ");
    private final JButton orderButton = new JButton("Order");
    
public interface OrderReplyCallback {
        void onOrderOk(String orderId);
        void onOrderFail(String reason);
    }
    
   public CartFrame(Cart cart, java.io.PrintWriter out, String username, OrderReplyCallback replyCallback) {
        super("Your Cart");
        this.cart = cart;
        this.out = out;
        this.username = username;
        this.replyCallback = replyCallback;

        model = new DefaultTableModel(
                new Object[]{"Item", "Price (SAR)", "Qty", "Subtotal (SAR)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);

        JButton backButton = new JButton("Back");
        JButton removeButton = new JButton("Remove selected");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(backButton);
        top.add(removeButton);

        JPanel bottom = new JPanel(new BorderLayout(10, 5));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bottom.add(noteLabel, BorderLayout.NORTH);
        bottom.add(totalLabel, BorderLayout.WEST);
        bottom.add(orderButton, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        backButton.addActionListener(e -> dispose());
        removeButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) cart.removeItem((String) model.getValueAt(row, 0));
        });
        orderButton.addActionListener(e -> onOrderClicked());

        // Subscribe; unsubscribing is not needed for a small project,
        // but a closed window just ignores updates.
        cart.addListener(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                cart.removeListener(CartFrame.this);
            }
        });
        refresh();

       // ===== Cart colors =====
java.awt.Color navy   = new java.awt.Color(47, 62, 78);
java.awt.Color orange = new java.awt.Color(245, 166, 35);
java.awt.Color light  = new java.awt.Color(244, 246, 248);

// Top and bottom strips
top.setBackground(navy);
bottom.setBackground(navy);

// Text on the navy strip
totalLabel.setForeground(java.awt.Color.WHITE);
noteLabel.setForeground(orange);

// Order button
orderButton.setBackground(orange);
orderButton.setForeground(java.awt.Color.WHITE);

// Back + Remove buttons
backButton.setBackground(orange);
backButton.setForeground(java.awt.Color.WHITE);

removeButton.setBackground(orange);
removeButton.setForeground(java.awt.Color.WHITE);

// Table area
table.setBackground(light);
table.getTableHeader().setBackground(orange);
        setSize(480, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
       

    /** May be called from any thread (e.g. the socket listener). */
    @Override
    public void cartChanged(String note) {
        SwingUtilities.invokeLater(() -> {
            refresh();
            noteLabel.setText(note == null ? " " : note);
        });
    }

    private void refresh() {
        model.setRowCount(0);
        List<Cart.Line> lines = cart.getLines();
        for (Cart.Line l : lines) {
            model.addRow(new Object[]{
                l.getName(),
                String.format("%.2f", l.getPrice()),
                l.getQuantity(),
                String.format("%.2f", l.getSubtotal())
            });
        }
        totalLabel.setText(String.format("Total: %.2f SAR", cart.getTotal()));
        orderButton.setEnabled(!lines.isEmpty());
    }
 private void onOrderClicked() {
        if (out == null) {
            JOptionPane.showMessageDialog(this, "Not connected to server.");
            return;
        }
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty.");
            return;
        }
        orderButton.setEnabled(false);
        noteLabel.setText("Sending order to server...");

        // Send on a worker thread so we don't freeze the EDT.
        new javax.swing.SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                // Cart.toProtocol() returns "name|qty;name|qty;..."
                out.println("ORDER:" + username + "|" + cart.toProtocol());
                return null;
            }
            @Override
            protected void done() {
                // The reply will arrive asynchronously via onOrderOk / onOrderFail below.
                // Don't re-enable the button here — wait for the server's reply.
            }
        }.execute();
    }
  public void onOrderOk(String orderId) {
        SwingUtilities.invokeLater(() -> {
            noteLabel.setText("Order confirmed: " + orderId);
            cart.clear();                  // empty the cart on success
            orderButton.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Order confirmed!\n" + orderId);
        });
    }

    //  called by BrowseFrame's listener thread when ORDER_FAIL arrives.
    public void onOrderFail(String reason) {
        SwingUtilities.invokeLater(() -> {
            noteLabel.setText("Order failed: " + reason);
            orderButton.setEnabled(true);
            JOptionPane.showMessageDialog(this,
                    "Order could not be placed:\n" + reason,
                    "Order failed", JOptionPane.WARNING_MESSAGE);
        });
    }
}
