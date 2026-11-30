package com.mycompany.fixit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/** Premium cart experience backed by the shared, thread-safe Cart model. */
public class CartFrame extends JFrame implements Cart.CartListener {
    private static final Color NAVY = new Color(36, 52, 71);
    private static final Color NAVY_DARK = new Color(27, 40, 56);
    private static final Color GOLD = new Color(245, 166, 35);
    private static final Color CANVAS = new Color(241, 244, 247);
    private static final Color MUTED = new Color(111, 125, 139);
    private static final Color LINE = new Color(225, 231, 237);
    private static final Color GREEN = new Color(49, 132, 99);

    private final Cart cart;
    private final java.io.PrintWriter out;
    private final String username;
    private final OrderReplyCallback replyCallback;
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel totalLabel = new JLabel("0.00 SAR");
    private final JLabel itemCountLabel = new JLabel("0 items");
    private final JLabel noteLabel = new JLabel("Your selected items are kept here.");
    private final JLabel emptyTitle = new JLabel("Your cart is taking a break");
    private final JLabel emptyCopy = new JLabel("Explore the collection and add the tools you need.");
    private final JPanel emptyPanel = new JPanel(new GridLayout(0, 1, 0, 9));
    private final JPanel tableArea = new JPanel(new java.awt.CardLayout());
    private final JButton orderButton = new JButton("Continue to confirmation  →");
    private final JButton decreaseButton = new JButton("−");
    private final JButton increaseButton = new JButton("+");
    private final JButton removeButton = new JButton("Remove item");

    public interface OrderReplyCallback {
        void onOrderOk(String orderId);
        void onOrderFail(String reason);
    }

    public CartFrame(Cart cart, java.io.PrintWriter out, String username,
                     OrderReplyCallback replyCallback) {
        super("FixIT | Your Cart");
        this.cart = cart;
        this.out = out;
        this.username = username;
        this.replyCallback = replyCallback;
        model = new DefaultTableModel(new Object[]{"PRODUCT", "UNIT PRICE", "QTY", "SUBTOTAL"}, 0) {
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
        setMinimumSize(new Dimension(760, 540));
        setSize(900, 610);
        setLocationRelativeTo(null);
    }

    private void buildInterface() {
        getContentPane().setBackground(CANVAS);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout(0, 7));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(23, 28, 22, 28));
        JLabel eyebrow = new JLabel("FIXIT  /  YOUR SELECTION");
        eyebrow.setForeground(GOLD);
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 9));
        JLabel title = new JLabel("Shopping cart");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel subtitle = new JLabel("A final look at your essentials before placing the order.");
        subtitle.setForeground(new Color(207, 218, 228));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 5));
        heading.setOpaque(false);
        heading.add(eyebrow);
        heading.add(title);
        heading.add(subtitle);
        header.add(heading, BorderLayout.WEST);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel itemsPanel = new JPanel(new BorderLayout(0, 12));
        itemsPanel.setOpaque(false);
        JPanel listHeading = new JPanel(new BorderLayout());
        listHeading.setOpaque(false);
        JLabel itemsTitle = new JLabel("Your items");
        itemsTitle.setForeground(NAVY_DARK);
        itemsTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        itemCountLabel.setForeground(MUTED);
        itemCountLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        listHeading.add(itemsTitle, BorderLayout.WEST);
        listHeading.add(itemCountLabel, BorderLayout.EAST);

        styleTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.getViewport().setBackground(Color.WHITE);
        itemsPanel.add(listHeading, BorderLayout.NORTH);
        tableArea.setOpaque(false);
        tableArea.add(scroll, "items");
        tableArea.add(emptyPanel, "empty");
        itemsPanel.add(tableArea, BorderLayout.CENTER);

        emptyPanel.setOpaque(true);
        emptyPanel.setBackground(Color.WHITE);
        emptyPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(42, 30, 42, 30)));
        emptyTitle.setHorizontalAlignment(SwingConstants.CENTER);
        emptyTitle.setForeground(NAVY);
        emptyTitle.setFont(new Font("SansSerif", Font.BOLD, 19));
        emptyCopy.setHorizontalAlignment(SwingConstants.CENTER);
        emptyCopy.setForeground(MUTED);
        emptyCopy.setFont(new Font("SansSerif", Font.PLAIN, 12));
        emptyPanel.add(emptyTitle);
        emptyPanel.add(emptyCopy);

        JPanel summary = new JPanel(new BorderLayout(0, 15));
        summary.setBackground(Color.WHITE);
        summary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        summary.setPreferredSize(new Dimension(245, 0));
        JLabel summaryEyebrow = new JLabel("ORDER SUMMARY");
        summaryEyebrow.setForeground(MUTED);
        summaryEyebrow.setFont(new Font("SansSerif", Font.BOLD, 9));
        JLabel summaryTitle = new JLabel("Summary");
        summaryTitle.setForeground(NAVY);
        summaryTitle.setFont(new Font("SansSerif", Font.BOLD, 19));
        JPanel summaryTop = new JPanel(new GridLayout(0, 1, 0, 6));
        summaryTop.setOpaque(false);
        summaryTop.add(summaryEyebrow);
        summaryTop.add(summaryTitle);

        JPanel totalBlock = new JPanel(new GridLayout(0, 1, 0, 7));
        totalBlock.setOpaque(false);
        JLabel totalCaption = new JLabel("TOTAL TO PAY");
        totalCaption.setForeground(MUTED);
        totalCaption.setFont(new Font("SansSerif", Font.BOLD, 9));
        totalLabel.setForeground(NAVY);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel taxNote = new JLabel("Prices shown in Saudi Riyal");
        taxNote.setForeground(MUTED);
        taxNote.setFont(new Font("SansSerif", Font.PLAIN, 10));
        totalBlock.add(totalCaption);
        totalBlock.add(totalLabel);
        totalBlock.add(taxNote);

        JPanel summaryBottom = new JPanel(new GridLayout(0, 1, 0, 10));
        summaryBottom.setOpaque(false);
        JLabel secureNote = new JLabel("<html><div style='width:185px'>Your order will be sent securely to the FixIT server for confirmation.</div></html>");
        secureNote.setForeground(MUTED);
        secureNote.setFont(new Font("SansSerif", Font.PLAIN, 10));
        orderButton.setBackground(GOLD);
        orderButton.setForeground(NAVY_DARK);
        orderButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        orderButton.setFocusPainted(false);
        orderButton.setBorder(BorderFactory.createEmptyBorder(13, 12, 13, 12));
        summaryBottom.add(secureNote);
        summaryBottom.add(orderButton);

        summary.add(summaryTop, BorderLayout.NORTH);
        summary.add(totalBlock, BorderLayout.CENTER);
        summary.add(summaryBottom, BorderLayout.SOUTH);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        leftActions.setOpaque(false);
        styleQuiet(decreaseButton);
        styleQuiet(increaseButton);
        styleQuiet(removeButton);
        decreaseButton.setToolTipText("Decrease selected quantity");
        increaseButton.setToolTipText("Increase selected quantity");
        leftActions.add(new JLabel("Selected item:"));
        leftActions.add(decreaseButton);
        leftActions.add(increaseButton);
        leftActions.add(removeButton);

        JPanel contentColumn = new JPanel(new BorderLayout(0, 14));
        contentColumn.setOpaque(false);
        contentColumn.add(itemsPanel, BorderLayout.CENTER);
        contentColumn.add(leftActions, BorderLayout.SOUTH);
        body.add(contentColumn, BorderLayout.CENTER);
        body.add(summary, BorderLayout.EAST);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(CANVAS);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 25, 16, 25));
        noteLabel.setForeground(MUTED);
        noteLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JButton continueButton = new JButton("←  Continue shopping");
        styleQuiet(continueButton);
        continueButton.addActionListener(e -> dispose());
        footer.add(continueButton, BorderLayout.WEST);
        footer.add(noteLabel, BorderLayout.EAST);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateSelectionActions();
        });
        decreaseButton.addActionListener(e -> changeSelectedQuantity(-1));
        increaseButton.addActionListener(e -> changeSelectedQuantity(1));
        removeButton.addActionListener(e -> removeSelected());
        orderButton.addActionListener(e -> onOrderClicked());

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        updateEmptyState();
    }

    private void styleTable() {
        table.setRowHeight(48);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(NAVY_DARK);
        table.setSelectionBackground(new Color(255, 244, 222));
        table.setSelectionForeground(NAVY_DARK);
        table.setGridColor(new Color(239, 242, 245));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 9));
        table.getTableHeader().setBackground(new Color(247, 249, 251));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(0, 39));
        table.getTableHeader().setReorderingAllowed(false);
    }

    private void styleQuiet(JButton button) {
        button.setBackground(new Color(246, 248, 250));
        button.setForeground(NAVY);
        button.setFont(new Font("SansSerif", Font.BOLD, 10));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void changeSelectedQuantity(int delta) {
        int row = table.getSelectedRow();
        if (row < 0) {
            noteLabel.setText("Select an item first.");
            return;
        }
        String name = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
        Cart.Line line = findLine(name);
        if (line == null) return;
        if (line.getQuantity() + delta < 1) {
            noteLabel.setText("Use Remove item to remove this product.");
            return;
        }
        cart.updateQuantity(name, line.getQuantity() + delta);
    }

    private Cart.Line findLine(String name) {
        for (Cart.Line line : cart.getLines()) if (line.getName().equals(name)) return line;
        return null;
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            noteLabel.setText("Select an item to remove it.");
            return;
        }
        String name = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
        cart.removeItem(name);
        noteLabel.setText("Item removed from your cart.");
    }

    @Override public void cartChanged(String note) {
        SwingUtilities.invokeLater(() -> {
            refresh();
            if (note != null && !note.isBlank()) noteLabel.setText(note);
        });
    }

    private void refresh() {
        String selectedName = null;
        int selected = table.getSelectedRow();
        if (selected >= 0 && selected < model.getRowCount()) {
            selectedName = (String) model.getValueAt(table.convertRowIndexToModel(selected), 0);
        }
        model.setRowCount(0);
        List<Cart.Line> lines = cart.getLines();
        int count = 0;
        for (Cart.Line line : lines) {
            count += line.getQuantity();
            model.addRow(new Object[]{line.getName(),
                String.format(java.util.Locale.ROOT, "%.2f SAR", line.getPrice()),
                line.getQuantity(),
                String.format(java.util.Locale.ROOT, "%.2f SAR", line.getSubtotal())});
        }
        if (selectedName != null) {
            for (int i = 0; i < model.getRowCount(); i++) {
                if (selectedName.equals(model.getValueAt(i, 0))) {
                    table.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
        totalLabel.setText(String.format(java.util.Locale.ROOT, "%.2f SAR", cart.getTotal()));
        itemCountLabel.setText(count + (count == 1 ? " item" : " items"));
        orderButton.setEnabled(!lines.isEmpty());
        updateSelectionActions();
        updateEmptyState();
    }

    private void updateSelectionActions() {
        boolean hasSelection = table.getSelectedRow() >= 0 && !cart.isEmpty();
        decreaseButton.setEnabled(hasSelection);
        increaseButton.setEnabled(hasSelection);
        removeButton.setEnabled(hasSelection);
    }

    private void updateEmptyState() {
        boolean empty = cart.isEmpty();
        ((java.awt.CardLayout) tableArea.getLayout()).show(tableArea, empty ? "empty" : "items");
        if (empty) {
            noteLabel.setText("Your cart is empty. Add something useful to get started.");
            orderButton.setEnabled(false);
            updateSelectionActions();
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
                "Confirm your FixIT order", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;

        orderButton.setEnabled(false);
        noteLabel.setText("Sending your order to the server...");
        new javax.swing.SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() {
                synchronized (out) {
                    out.println("ORDER:" + username + "|" + cart.toProtocol());
                    return !out.checkError();
                }
            }
            @Override protected void done() {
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
            cart.clear();
            noteLabel.setText("Order confirmed: " + orderId);
            orderButton.setEnabled(false);
            if (replyCallback != null) replyCallback.onOrderOk(orderId);
            JOptionPane.showMessageDialog(this,
                    "Your order has been confirmed.\n" + orderId,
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
