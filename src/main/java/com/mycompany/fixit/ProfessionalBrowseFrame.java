package com.mycompany.fixit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SpinnerNumberModel;
import javax.swing.JSpinner;
import javax.swing.border.EmptyBorder;

/**
 * Modern, data-driven FixIT storefront. The original BrowseFrame is retained
 * for compatibility with the NetBeans form project, while new sessions use
 * this catalog so new products do not require hard-coded UI branches.
 */
public class ProfessionalBrowseFrame extends JFrame {
    private static final Color NAVY = new Color(36, 52, 71);
    private static final Color MUSTARD = new Color(245, 166, 35);
    private static final Color CANVAS = new Color(239, 243, 247);
    private static final Color MUTED = new Color(104, 119, 134);
    private static final Color WHITE = Color.WHITE;

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final String username;
    private final Cart cart = new Cart();
    private final List<Order> orderHistory = new ArrayList<>();

    private List<Item> items;
    private String selectedCategory = "All products";
    private CartFrame cartFrame;
    private OrderHistoryFrame orderHistoryFrame;

    private final JPanel productGrid = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> categoryFilter =
            new JComboBox<>(new String[]{"All products", Inventory.CAT_PARTS,
                Inventory.CAT_NET, Inventory.CAT_ACC, Inventory.CAT_REPAIR});
    private final JLabel resultCount = new JLabel();
    private final JLabel connectionStatus = new JLabel("● Connected");

    public ProfessionalBrowseFrame(Socket socket, BufferedReader in, PrintWriter out,
                                   List<Item> items, String username) {
        super("FixIT | Repair Tools & Components");
        this.socket = socket;
        this.in = in;
        this.out = out;
        this.items = new ArrayList<>(items);
        this.username = username;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 720));
        setSize(1240, 820);
        setLocationRelativeTo(null);
        buildInterface();
        renderProducts();
        startServerListener();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                try {
                    socket.close();
                } catch (IOException ignored) {
                    // The window is already closing.
                }
            }
        });
    }

    private void buildInterface() {
        getContentPane().setBackground(CANVAS);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(18, 26, 18, 26));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("FixIT");
        logo.setForeground(WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 27));
        JLabel tagline = new JLabel("REPAIR TOOLS & COMPONENTS");
        tagline.setForeground(new Color(202, 213, 224));
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 10));
        brand.add(logo);
        brand.add(Box.createVerticalStrut(2));
        brand.add(tagline);

        JPanel account = new JPanel();
        account.setOpaque(false);
        account.setLayout(new BoxLayout(account, BoxLayout.Y_AXIS));
        JLabel user = new JLabel("Welcome, " + username);
        user.setForeground(WHITE);
        user.setFont(new Font("SansSerif", Font.BOLD, 13));
        connectionStatus.setForeground(new Color(147, 226, 178));
        connectionStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        account.add(user);
        account.add(Box.createVerticalStrut(5));
        account.add(connectionStatus);

        header.add(brand, BorderLayout.WEST);
        header.add(account, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(WHITE);
        sidebar.setBorder(new EmptyBorder(24, 18, 24, 18));
        sidebar.setPreferredSize(new Dimension(218, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel explore = new JLabel("EXPLORE");
        explore.setForeground(MUTED);
        explore.setFont(new Font("SansSerif", Font.BOLD, 11));
        explore.setBorder(new EmptyBorder(0, 8, 14, 0));
        sidebar.add(explore);
        addCategoryButton(sidebar, "All products");
        addCategoryButton(sidebar, Inventory.CAT_PARTS);
        addCategoryButton(sidebar, Inventory.CAT_NET);
        addCategoryButton(sidebar, Inventory.CAT_ACC);
        addCategoryButton(sidebar, Inventory.CAT_REPAIR);
        sidebar.add(Box.createVerticalStrut(28));

        JLabel supportTitle = new JLabel("YOUR ACCOUNT");
        supportTitle.setForeground(MUTED);
        supportTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        supportTitle.setBorder(new EmptyBorder(0, 8, 14, 0));
        sidebar.add(supportTitle);
        JButton orders = navButton("Order history");
        orders.addActionListener(e -> openOrderHistory());
        sidebar.add(orders);
        JButton cartButton = navButton("Shopping cart");
        cartButton.addActionListener(e -> openCart());
        sidebar.add(cartButton);
        sidebar.add(Box.createVerticalGlue());

        JLabel note = new JLabel("<html><div style='width:155px'>A better way to find the tools and components that keep your technology running.</div></html>");
        note.setForeground(MUTED);
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sidebar.add(note);

        add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(24, 26, 26, 26));

        JPanel intro = new JPanel();
        intro.setOpaque(false);
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Find the right tool for the job.");
        heading.setForeground(NAVY);
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel subtitle = new JLabel("Browse components, networking essentials, and repair accessories.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        intro.add(heading);
        intro.add(Box.createVerticalStrut(6));
        intro.add(subtitle);

        JPanel controls = new JPanel(new BorderLayout(12, 0));
        controls.setOpaque(false);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setToolTipText("Search products");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 223, 231)),
                new EmptyBorder(10, 12, 10, 12)));
        categoryFilter.setFont(new Font("SansSerif", Font.PLAIN, 12));
        categoryFilter.setPreferredSize(new Dimension(190, 40));
        controls.add(searchField, BorderLayout.CENTER);
        controls.add(categoryFilter, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(intro, BorderLayout.NORTH);
        top.add(controls, BorderLayout.CENTER);
        top.add(resultCount, BorderLayout.SOUTH);

        productGrid.setOpaque(false);
        productGrid.setBorder(new EmptyBorder(2, 2, 12, 2));
        JScrollPane scroll = new JScrollPane(productGrid);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CANVAS);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        content.add(top, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { renderProducts(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { renderProducts(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { renderProducts(); }
        });
        categoryFilter.addActionListener(e -> {
            selectedCategory = (String) categoryFilter.getSelectedItem();
            renderProducts();
        });
    }

    private void addCategoryButton(JPanel sidebar, String category) {
        JButton button = navButton(category);
        button.addActionListener(e -> {
            selectedCategory = category;
            categoryFilter.setSelectedItem(category);
            renderProducts();
        });
        sidebar.add(button);
    }

    private JButton navButton(String label) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setFont(new Font("SansSerif", Font.PLAIN, 12));
        button.setForeground(NAVY);
        button.setBackground(WHITE);
        button.setBorder(new EmptyBorder(11, 9, 11, 9));
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(LEFT_ALIGNMENT);
        return button;
    }

    private void renderProducts() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::renderProducts);
            return;
        }
        productGrid.removeAll();
        String query = searchField.getText().trim().toLowerCase();
        int shown = 0;

        for (Item item : items) {
            boolean categoryMatches = "All products".equals(selectedCategory)
                    || selectedCategory.equals(item.getCategory());
            boolean textMatches = item.getName().toLowerCase().contains(query)
                    || item.getCategory().toLowerCase().contains(query);
            if (!categoryMatches || !textMatches) {
                continue;
            }
            productGrid.add(createProductCard(item));
            shown++;
        }

        resultCount.setText(shown + (shown == 1 ? " product" : " products"));
        resultCount.setForeground(MUTED);
        resultCount.setFont(new Font("SansSerif", Font.BOLD, 11));
        if (shown == 0) {
            JPanel empty = new JPanel(new BorderLayout());
            empty.setOpaque(false);
            JLabel message = new JLabel("No products match your search. Try another keyword or category.");
            message.setForeground(MUTED);
            empty.add(message, BorderLayout.NORTH);
            productGrid.add(empty);
        }
        productGrid.revalidate();
        productGrid.repaint();
    }

    private JPanel createProductCard(Item item) {
        JPanel card = new JPanel();
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 229, 236)),
                new EmptyBorder(16, 16, 16, 16)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel category = new JLabel(item.getCategory().toUpperCase());
        category.setForeground(MUTED);
        category.setFont(new Font("SansSerif", Font.BOLD, 9));
        JLabel name = new JLabel("<html><div style='width:250px'>" + escapeHtml(item.getName()) + "</div></html>");
        name.setForeground(NAVY);
        name.setFont(new Font("SansSerif", Font.BOLD, 16));
        name.setBorder(new EmptyBorder(8, 0, 10, 0));

        JPanel visual = new JPanel(new BorderLayout());
        visual.setBackground(new Color(246, 248, 250));
        visual.setPreferredSize(new Dimension(280, 104));
        visual.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        String fallbackIcon = Inventory.CAT_REPAIR.equals(item.getCategory()) ? "🔧"
                : Inventory.CAT_NET.equals(item.getCategory()) ? "⌁" : "◈";
        JLabel icon = new JLabel(fallbackIcon, JLabel.CENTER);
        icon.setForeground(new Color(176, 188, 199));
        icon.setFont(new Font("SansSerif", Font.BOLD, 25));
        java.net.URL imageUrl = getClass().getResource(
                "/com/mycompany/fixit/images/" + item.getImagePath());
        if (imageUrl != null) {
            javax.swing.ImageIcon source = new javax.swing.ImageIcon(imageUrl);
            java.awt.Image scaled = source.getImage().getScaledInstance(
                    112, 88, java.awt.Image.SCALE_SMOOTH);
            icon.setText("");
            icon.setIcon(new javax.swing.ImageIcon(scaled));
        }
        visual.add(icon, BorderLayout.CENTER);

        JLabel price = new JLabel(String.format(java.util.Locale.ROOT, "%.2f SAR", item.getPrice()));
        price.setForeground(NAVY);
        price.setFont(new Font("SansSerif", Font.BOLD, 17));
        JLabel stock = new JLabel(item.getQuantity() > 0
                ? item.getQuantity() + " in stock" : "Out of stock");
        stock.setForeground(item.getQuantity() > 0 ? new Color(40, 137, 89) : new Color(190, 65, 65));
        stock.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JPanel purchase = new JPanel(new BorderLayout(8, 0));
        purchase.setOpaque(false);
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1,
                Math.max(1, item.getQuantity()), 1));
        quantity.setPreferredSize(new Dimension(62, 34));
        JButton add = new JButton("Add to cart");
        add.setBackground(MUSTARD);
        add.setForeground(NAVY);
        add.setFont(new Font("SansSerif", Font.BOLD, 11));
        add.setFocusPainted(false);
        add.setEnabled(item.getQuantity() > 0);
        add.addActionListener(e -> {
            int added = cart.addItem(item, (Integer) quantity.getValue());
            if (added > 0) {
                JOptionPane.showMessageDialog(this, added + " item(s) added to your cart.",
                        "Added to cart", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "This quantity is no longer available.",
                        "Stock updated", JOptionPane.WARNING_MESSAGE);
            }
        });
        purchase.add(quantity, BorderLayout.WEST);
        purchase.add(add, BorderLayout.CENTER);

        card.add(category);
        card.add(name);
        card.add(visual);
        card.add(Box.createVerticalStrut(12));
        card.add(price);
        card.add(Box.createVerticalStrut(4));
        card.add(stock);
        card.add(Box.createVerticalStrut(12));
        card.add(purchase);
        return card;
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    private void openCart() {
        if (cartFrame == null || !cartFrame.isDisplayable()) {
            cartFrame = new CartFrame(cart, out, username, new CartFrame.OrderReplyCallback() {
                @Override public void onOrderOk(String orderId) { requestOrderHistory(); }
                @Override public void onOrderFail(String reason) { }
            });
        }
        cartFrame.setVisible(true);
        cartFrame.toFront();
    }

    private void openOrderHistory() {
        if (orderHistoryFrame == null || !orderHistoryFrame.isDisplayable()) {
            orderHistoryFrame = new OrderHistoryFrame(orderHistory, out, username);
        }
        orderHistoryFrame.setVisible(true);
        orderHistoryFrame.toFront();
        requestOrderHistory();
    }

    private void requestOrderHistory() {
        if (out != null) {
            synchronized (out) {
                out.println("GET_ORDERS");
            }
        }
    }

    private void startServerListener() {
        Thread listener = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.startsWith("STOCK:")) {
                        List<Item> fresh = Inventory.parseProtocolString(line);
                        cart.onStockUpdate(fresh);
                        SwingUtilities.invokeLater(() -> {
                            items = fresh;
                            renderProducts();
                        });
                    } else if (line.startsWith("ORDER_OK:")) {
                        String orderId = line.substring("ORDER_OK:".length());
                        SwingUtilities.invokeLater(() -> {
                            if (cartFrame != null && cartFrame.isDisplayable()) {
                                cartFrame.onOrderOk(orderId);
                            }
                            requestOrderHistory();
                        });
                    } else if (line.startsWith("ORDER_FAIL:")) {
                        String reason = line.substring("ORDER_FAIL:".length());
                        SwingUtilities.invokeLater(() -> {
                            if (cartFrame != null && cartFrame.isDisplayable()) {
                                cartFrame.onOrderFail(reason);
                            } else {
                                JOptionPane.showMessageDialog(this, reason,
                                        "Order could not be placed", JOptionPane.WARNING_MESSAGE);
                            }
                        });
                    } else if (line.startsWith("CANCEL_OK:")) {
                        String id = line.substring("CANCEL_OK:".length());
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(this, "Order cancelled: " + id);
                            requestOrderHistory();
                        });
                    } else if (line.startsWith("CANCEL_FAIL:")) {
                        String reason = line.substring("CANCEL_FAIL:".length());
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                                reason, "Cancellation failed", JOptionPane.WARNING_MESSAGE));
                    } else if (line.startsWith("ORDER_HISTORY:")) {
                        List<Order> freshOrders = new ArrayList<>();
                        String body = line.substring("ORDER_HISTORY:".length());
                        for (String part : body.split(";")) {
                            if (!part.isBlank()) {
                                try {
                                    freshOrders.add(Order.fromProtocol(part));
                                } catch (RuntimeException malformed) {
                                    System.err.println("Ignored malformed order-history record.");
                                }
                            }
                        }
                        SwingUtilities.invokeLater(() -> {
                            orderHistory.clear();
                            orderHistory.addAll(freshOrders);
                            if (orderHistoryFrame != null && orderHistoryFrame.isDisplayable()) {
                                orderHistoryFrame.refreshFromServer(new ArrayList<>(freshOrders));
                            }
                        });
                    } else if (line.startsWith("STATUS:")) {
                        String statusMessage = line.substring("STATUS:".length());
                        SwingUtilities.invokeLater(() -> {
                            connectionStatus.setText("● " + statusMessage);
                            connectionStatus.setForeground(new Color(255, 190, 100));
                        });
                    }
                }
                showDisconnected();
            } catch (IOException e) {
                showDisconnected();
            }
        }, "fixit-server-listener");
        listener.setDaemon(true);
        listener.start();
    }

    private void showDisconnected() {
        SwingUtilities.invokeLater(() -> {
            if (!isDisplayable()) return;
            connectionStatus.setText("● Disconnected");
            connectionStatus.setForeground(new Color(255, 170, 150));
            JOptionPane.showMessageDialog(this,
                    "The connection to the FixIT server was lost. Please reconnect.",
                    "Connection lost", JOptionPane.WARNING_MESSAGE);
        });
    }
}
