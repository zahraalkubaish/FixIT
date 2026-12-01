package com.mycompany.fixit;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.Scrollable;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Premium FixIT storefront. Built with native Swing painting and lightweight
 * timers so the interface remains responsive without external UI dependencies.
 */
public class ProfessionalBrowseFrame extends JFrame implements Cart.CartListener {
    private static final Color NAVY = new Color(29, 43, 59);
    private static final Color NAVY_2 = new Color(42, 61, 81);
    private static final Color GOLD = new Color(245, 174, 55);
    private static final Color GOLD_SOFT = new Color(255, 244, 222);
    private static final Color CANVAS = new Color(246, 247, 249);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(39, 52, 67);
    private static final Color MUTED = new Color(125, 137, 150);
    private static final Color LINE = new Color(231, 234, 238);
    private static final Color GREEN = new Color(44, 143, 101);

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
    private PartPassportFrame partPassportFrame;
    private final JPanel productGrid = new ResponsiveProductGrid();
    private final JTextField searchField = new JTextField();
    private final JLabel resultCount = new JLabel();
    private final CartCountBadge cartCount = new CartCountBadge();
    private final JLabel toast = new JLabel(" ");
    private final JLabel connectionStatus = new JLabel("●  Connected");
    private final JPanel categoryRail = new JPanel();
    private final JScrollPane productScroll;
    private Timer toastTimer;

    public ProfessionalBrowseFrame(Socket socket, BufferedReader in, PrintWriter out,
                                   List<Item> items, String username) {
        super("FixIT | Professional Repair Supply");
        this.socket = socket;
        this.in = in;
        this.out = out;
        this.items = new ArrayList<>(items);
        this.username = username;

        productScroll = new JScrollPane(productGrid);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(980, 680));
        setSize(1320, 860);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        cart.addListener(this);
        buildInterface();
        renderProducts(false);
        startServerListener();

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) {
                cart.removeListener(ProfessionalBrowseFrame.this);
                try { socket.close(); } catch (IOException ignored) { }
            }
        });
    }

    private void buildInterface() {
        getContentPane().setBackground(CANVAS);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainContent(), BorderLayout.CENTER);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(17, 30, 17, 30));
        header.setPreferredSize(new Dimension(0, 82));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.setOpaque(false);
        JLabel mark = new JLabel("F");
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setForeground(NAVY);
        mark.setFont(new Font("SansSerif", Font.BOLD, 20));
        mark.setOpaque(true);
        mark.setBackground(GOLD);
        mark.setPreferredSize(new Dimension(42, 42));
        mark.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("FixIT");
        name.setForeground(WHITE);
        name.setFont(new Font("SansSerif", Font.BOLD, 23));
        JLabel descriptor = new JLabel("REPAIR SUPPLY");
        descriptor.setForeground(new Color(181, 194, 207));
        descriptor.setFont(new Font("SansSerif", Font.BOLD, 9));
        brandText.add(name);
        brandText.add(Box.createVerticalStrut(1));
        brandText.add(descriptor);
        brand.add(mark);
        brand.add(Box.createHorizontalStrut(12));
        brand.add(brandText);

        JPanel searchWrap = new JPanel(new BorderLayout(10, 0));
        searchWrap.setOpaque(true);
        searchWrap.setBackground(new Color(48, 65, 83));
        searchWrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(74, 91, 108)),
                new EmptyBorder(0, 14, 0, 14)));
        JLabel searchIcon = new JLabel("⌕");
        searchIcon.setForeground(new Color(199, 209, 218));
        searchIcon.setFont(new Font("SansSerif", Font.PLAIN, 23));
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setForeground(WHITE);
        searchField.setBackground(new Color(48, 65, 83));
        searchField.setCaretColor(new Color(255, 209, 120));
        searchField.setSelectionColor(GOLD);
        searchField.setSelectedTextColor(NAVY);
        searchField.setOpaque(true);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createEmptyBorder(9, 0, 9, 0));
        searchField.setPreferredSize(new Dimension(240, 40));
        searchField.setMinimumSize(new Dimension(160, 36));
        searchField.setToolTipText("Search tools, components, and accessories");
        searchField.putClientProperty("JTextField.placeholderText", "Search products, tools, components...");
        searchWrap.add(searchIcon, BorderLayout.WEST);
        searchWrap.add(searchField, BorderLayout.CENTER);
        searchWrap.setPreferredSize(new Dimension(340, 44));
        searchWrap.setMinimumSize(new Dimension(220, 42));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        actions.setOpaque(false);
        JButton guides = headerAction("Repair guides");
        guides.addActionListener(e -> openRepairGuides());
        JButton passports = headerAction("Part Passport");
        passports.addActionListener(e -> openPartPassport());
        JButton repairService = headerAction("Repair service");
        repairService.addActionListener(e -> openRepairService());
        JButton orders = headerAction("My orders");
        orders.addActionListener(e -> openOrderHistory());
        JButton cartButton = headerAction("Cart");
        cartButton.setForeground(GOLD);
        cartButton.addActionListener(e -> openCart());
        cartButton.setIcon(new CartIcon());
        cartButton.setIconTextGap(7);
        cartCount.setText("0");
        cartCount.setToolTipText("Items in your cart");
        cartButton.add(cartCount);
        actions.add(guides);
        actions.add(passports);
        actions.add(repairService);
        actions.add(orders);
        actions.add(cartButton);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        JLabel user = new JLabel(username);
        user.setForeground(WHITE);
        user.setFont(new Font("SansSerif", Font.BOLD, 11));
        connectionStatus.setForeground(new Color(147, 222, 177));
        connectionStatus.setFont(new Font("SansSerif", Font.PLAIN, 10));
        right.add(user);
        right.add(Box.createVerticalStrut(5));
        right.add(connectionStatus);

        JPanel actionUser = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionUser.setOpaque(false);
        actionUser.add(actions);
        actionUser.add(right);

        header.add(brand, BorderLayout.WEST);
        header.add(searchWrap, BorderLayout.CENTER);
        header.add(actionUser, BorderLayout.EAST);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { renderProducts(true); }
            @Override public void removeUpdate(DocumentEvent e) { renderProducts(true); }
            @Override public void changedUpdate(DocumentEvent e) { renderProducts(true); }
        });
        return header;
    }

    private JButton headerAction(String text) {
        JButton button = new JButton(text);
        button.setForeground(new Color(229, 235, 241));
        button.setBackground(NAVY);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setBorder(new EmptyBorder(10, 8, 10, 8));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { button.setForeground(GOLD); }
            @Override public void mouseExited(MouseEvent e) {
                button.setForeground("Cart".equals(text) ? GOLD : new Color(229, 235, 241));
            }
        });
        return button;
    }

    private JComponent buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(WHITE);
        side.setPreferredSize(new Dimension(226, 0));
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, LINE));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(28, 18, 24, 18));

        JLabel section = eyebrow("DISCOVER");
        section.setBorder(new EmptyBorder(0, 12, 15, 0));
        side.add(section);
        categoryRail.setOpaque(false);
        categoryRail.setLayout(new BoxLayout(categoryRail, BoxLayout.Y_AXIS));
        addCategoryButton("All products", "▦");
        addCategoryButton(Inventory.CAT_PARTS, "◈");
        addCategoryButton(Inventory.CAT_NET, "⌁");
        addCategoryButton(Inventory.CAT_ACC, "◇");
        addCategoryButton(Inventory.CAT_REPAIR, "⚒");
        side.add(categoryRail);

        side.add(Box.createVerticalStrut(30));
        JLabel account = eyebrow("YOUR SPACE");
        account.setBorder(new EmptyBorder(0, 12, 12, 0));
        side.add(account);
        JButton history = sideButton("Order history", "↗");
        history.addActionListener(e -> openOrderHistory());
        side.add(history);
        JButton cartLink = sideButton("Shopping cart", "＋");
        cartLink.addActionListener(e -> openCart());
        side.add(cartLink);
        side.add(Box.createVerticalGlue());

        JPanel help = new JPanel();
        help.setOpaque(true);
        help.setBackground(new Color(248, 249, 250));
        help.setBorder(new EmptyBorder(16, 14, 16, 14));
        help.setLayout(new BoxLayout(help, BoxLayout.Y_AXIS));
        JLabel helpTitle = new JLabel("Need the right tool?");
        helpTitle.setForeground(TEXT);
        helpTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel helpCopy = new JLabel("<html><div style='width:155px'>Explore our repair and networking essentials, all in one place.</div></html>");
        helpCopy.setForeground(MUTED);
        helpCopy.setFont(new Font("SansSerif", Font.PLAIN, 10));
        help.add(helpTitle);
        help.add(Box.createVerticalStrut(7));
        help.add(helpCopy);
        side.add(help);
        return side;
    }

    private JLabel eyebrow(String value) {
        JLabel label = new JLabel(value);
        label.setForeground(MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        return label;
    }

    private void addCategoryButton(String name, String symbol) {
        JButton button = sideButton(name, symbol);
        button.setName(name);
        button.addActionListener(e -> {
            selectedCategory = name;
            refreshCategoryButtons();
            renderProducts(true);
        });
        categoryRail.add(button);
        categoryRail.add(Box.createVerticalStrut(5));
    }

    private JButton sideButton(String label, String symbol) {
        JButton button = new JButton(symbol + "    " + label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.PLAIN, 12));
        button.setForeground(TEXT);
        button.setBackground(WHITE);
        button.setBorder(new EmptyBorder(12, 12, 12, 8));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (!label.equals(selectedCategory)) button.setBackground(new Color(247, 248, 250));
            }
            @Override public void mouseExited(MouseEvent e) { refreshCategoryButtons(); }
        });
        return button;
    }

    private void refreshCategoryButtons() {
        for (Component component : categoryRail.getComponents()) {
            if (component instanceof JButton button) {
                boolean active = button.getName() != null && button.getName().equals(selectedCategory);
                button.setBackground(active ? GOLD_SOFT : WHITE);
                button.setForeground(active ? NAVY : TEXT);
                button.setFont(new Font("SansSerif", active ? Font.BOLD : Font.PLAIN, 12));
            }
        }
    }

    private JComponent buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(CANVAS);
        content.setBorder(new EmptyBorder(26, 30, 22, 30));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(buildHero());
        top.add(Box.createVerticalStrut(24));

        JPanel section = new JPanel(new BorderLayout());
        section.setOpaque(false);
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Explore the collection");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        JLabel subtitle = new JLabel("Carefully selected essentials for every setup and repair.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);
        resultCount.setForeground(MUTED);
        resultCount.setFont(new Font("SansSerif", Font.BOLD, 10));
        section.add(heading, BorderLayout.WEST);
        section.add(resultCount, BorderLayout.EAST);
        top.add(section);

        productGrid.setOpaque(false);
        productGrid.setBorder(new EmptyBorder(2, 2, 18, 2));
        productScroll.setBorder(BorderFactory.createEmptyBorder());
        productScroll.setOpaque(false);
        productScroll.getViewport().setOpaque(false);
        productScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        productScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        productScroll.getVerticalScrollBar().setUnitIncrement(22);
        productScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        productScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                int width = productScroll.getViewport().getWidth();
                // Keep three useful product cards on normal desktop widths,
                // then gracefully reduce columns as the available area narrows.
                int columns = width >= 760 ? 3 : width >= 500 ? 2 : 1;
                GridLayout layout = (GridLayout) productGrid.getLayout();
                if (layout.getColumns() != columns) {
                    layout.setColumns(columns);
                    productGrid.revalidate();
                }
            }
        });
        content.add(top, BorderLayout.NORTH);
        content.add(productScroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        toast.setForeground(GREEN);
        toast.setFont(new Font("SansSerif", Font.BOLD, 11));
        bottom.add(toast, BorderLayout.WEST);
        JLabel foot = new JLabel("FIXIT  •  TOOLS THAT KEEP YOU MOVING");
        foot.setForeground(new Color(157, 166, 175));
        foot.setFont(new Font("SansSerif", Font.BOLD, 9));
        bottom.add(foot, BorderLayout.EAST);
        content.add(bottom, BorderLayout.SOUTH);
        return content;
    }

    private JComponent buildHero() {
        HeroPanel hero = new HeroPanel();
        hero.setLayout(new BorderLayout());
        hero.setBorder(new EmptyBorder(22, 32, 22, 30));
        hero.setPreferredSize(new Dimension(0, 230));
        hero.setMinimumSize(new Dimension(0, 230));

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel tag = new JLabel("THE FIXIT COLLECTION  /  2026");
        tag.setForeground(GOLD);
        tag.setFont(new Font("SansSerif", Font.BOLD, 9));
        JLabel headline = new JLabel("<html>Make every repair<br>count.</html>");
        headline.setForeground(WHITE);
        headline.setFont(new Font("SansSerif", Font.BOLD, 32));
        JLabel desc = new JLabel("Professional tools. Essential components. Smarter work.");
        desc.setForeground(new Color(211, 220, 228));
        desc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JButton explore = new JButton("Explore repair tools   →");
        explore.setBackground(GOLD);
        explore.setForeground(NAVY);
        explore.setFont(new Font("SansSerif", Font.BOLD, 10));
        explore.setFocusPainted(false);
        explore.setOpaque(true);
        explore.setBorderPainted(false);
        explore.setMargin(new Insets(0, 0, 0, 0));
        explore.setBorder(new EmptyBorder(11, 16, 11, 16));
        explore.setPreferredSize(new Dimension(190, 42));
        explore.setMinimumSize(new Dimension(190, 42));
        explore.setMaximumSize(new Dimension(190, 42));
        explore.setAlignmentX(Component.LEFT_ALIGNMENT);
        explore.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        explore.addActionListener(e -> {
            selectedCategory = Inventory.CAT_REPAIR;
            refreshCategoryButtons();
            renderProducts(true);
        });
        copy.add(tag);
        copy.add(Box.createVerticalStrut(8));
        copy.add(headline);
        copy.add(Box.createVerticalStrut(6));
        copy.add(desc);
        copy.add(Box.createVerticalStrut(13));
        copy.add(explore);
        hero.add(copy, BorderLayout.WEST);
        return hero;
    }

    private void renderProducts(boolean animate) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> renderProducts(animate));
            return;
        }
        productGrid.removeAll();
        String query = searchField.getText().trim().toLowerCase(java.util.Locale.ROOT);
        int shown = 0;
        for (Item item : items) {
            boolean categoryMatches = "All products".equals(selectedCategory)
                    || selectedCategory.equals(item.getCategory());
            boolean textMatches = item.getName().toLowerCase(java.util.Locale.ROOT).contains(query)
                    || item.getCategory().toLowerCase(java.util.Locale.ROOT).contains(query);
            if (!categoryMatches || !textMatches) continue;
            productGrid.add(createProductCard(item, shown, animate));
            shown++;
        }
        resultCount.setText(String.format("%02d  PRODUCTS", shown));
        if (shown == 0) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JLabel message = new JLabel("No matches found. Try a different search.");
            message.setForeground(MUTED);
            message.setFont(new Font("SansSerif", Font.PLAIN, 13));
            empty.add(message);
            productGrid.add(empty);
        }
        productGrid.revalidate();
        productGrid.repaint();
    }

    private JPanel createProductCard(Item item, int index, boolean animate) {
        ProductCard card = new ProductCard(animate, index);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(13, 13, 14, 13));

        JPanel topLine = new JPanel(new BorderLayout());
        topLine.setOpaque(false);
        JLabel category = new JLabel(item.getCategory().toUpperCase(java.util.Locale.ROOT));
        category.setForeground(MUTED);
        category.setFont(new Font("SansSerif", Font.BOLD, 8));
        JLabel stock = new JLabel(item.getQuantity() > 0 ? "IN STOCK" : "SOLD OUT");
        stock.setForeground(item.getQuantity() > 0 ? GREEN : new Color(185, 78, 78));
        stock.setFont(new Font("SansSerif", Font.BOLD, 8));
        topLine.add(category, BorderLayout.WEST);
        topLine.add(stock, BorderLayout.EAST);

        JPanel artwork = new JPanel(new GridBagLayout());
        artwork.setOpaque(true);
        artwork.setBackground(new Color(247, 248, 249));
        artwork.setPreferredSize(new Dimension(200, 132));
        artwork.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        artwork.setMinimumSize(new Dimension(0, 118));
        JLabel image = new JLabel();
        image.setHorizontalAlignment(SwingConstants.CENTER);
        java.net.URL imageUrl = getClass().getResource(
                "/com/mycompany/fixit/images/" + item.getImagePath());

        // Also support running the project directly from an IDE source checkout.
        // In that case Maven resources may not yet have been copied to target/classes.
        if (imageUrl == null) {
            java.io.File sourceImage = new java.io.File(
                    "src/main/resources/com/mycompany/fixit/images/" + item.getImagePath());
            if (!sourceImage.isFile()) {
                sourceImage = new java.io.File("images/" + item.getImagePath());
            }
            if (sourceImage.isFile()) {
                try { imageUrl = sourceImage.toURI().toURL(); }
                catch (java.net.MalformedURLException ignored) { }
            }
        }

        if (imageUrl != null) {
            ImageIcon source = new ImageIcon(imageUrl);
            Image original = source.getImage();
            int originalWidth = source.getIconWidth();
            int originalHeight = source.getIconHeight();
            if (originalWidth > 0 && originalHeight > 0) {
                double fit = Math.min(136.0 / originalWidth, 112.0 / originalHeight);
                int imageWidth = Math.max(1, (int) Math.round(originalWidth * fit));
                int imageHeight = Math.max(1, (int) Math.round(originalHeight * fit));
                Image scaled = original.getScaledInstance(imageWidth, imageHeight, Image.SCALE_SMOOTH);
                image.setIcon(new ImageIcon(scaled));
                image.setToolTipText(item.getName());
            } else {
                image.setIcon(new CategoryArtwork(item.getCategory(), item.getName()));
            }
        } else {
            image.setIcon(new CategoryArtwork(item.getCategory(), item.getName()));
        }
        artwork.add(image);

        JLabel name = new JLabel("<html><div style='width:190px;text-align:center'>" + escapeHtml(item.getName()) + "</div></html>");
        name.setHorizontalAlignment(SwingConstants.CENTER);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        name.setForeground(TEXT);
        name.setFont(new Font("SansSerif", Font.BOLD, 14));
        name.setBorder(new EmptyBorder(12, 0, 5, 0));

        JPanel priceLine = new JPanel(new BorderLayout());
        priceLine.setOpaque(false);
        JLabel price = new JLabel(String.format(java.util.Locale.ROOT, "%.2f SAR", item.getPrice()));
        price.setForeground(NAVY);
        price.setFont(new Font("SansSerif", Font.BOLD, 17));
        JLabel qtyLabel = new JLabel(item.getQuantity() + " available");
        qtyLabel.setForeground(MUTED);
        qtyLabel.setFont(new Font("SansSerif", Font.PLAIN, 9));
        priceLine.add(price, BorderLayout.WEST);
        priceLine.add(qtyLabel, BorderLayout.EAST);

        JPanel purchase = new JPanel(new BorderLayout(9, 0));
        purchase.setOpaque(false);
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1,
                Math.max(1, item.getQuantity()), 1));
        quantity.setPreferredSize(new Dimension(57, 36));
        quantity.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JButton add = new JButton("Add to cart  +");
        add.setBackground(NAVY);
        add.setForeground(WHITE);
        add.setFont(new Font("SansSerif", Font.BOLD, 10));
        add.setFocusPainted(false);
        add.setBorder(new EmptyBorder(10, 9, 10, 9));
        add.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        add.setEnabled(item.getQuantity() > 0);
        add.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (add.isEnabled()) add.setBackground(NAVY_2);
            }
            @Override public void mouseExited(MouseEvent e) { add.setBackground(NAVY); }
        });
        add.addActionListener(e -> {
            int amount = cart.addItem(item, (Integer) quantity.getValue());
            if (amount > 0) showToast(amount + " × " + item.getName() + " added to your cart");
            else showToast("The requested quantity is no longer available");
        });
        purchase.add(quantity, BorderLayout.WEST);
        purchase.add(add, BorderLayout.CENTER);

        card.add(topLine);
        card.add(Box.createVerticalStrut(10));
        card.add(artwork);
        card.add(Box.createVerticalStrut(4));
        card.add(name);
        card.add(priceLine);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(12));
        card.add(purchase);
        attachHover(card);
        return card;
    }

    private void showProductImageZoom(String productName, Image original) {
        JDialog dialog = new JDialog(this, productName + " — image preview", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout(12, 12));

        JLabel preview = new JLabel();
        preview.setHorizontalAlignment(SwingConstants.CENTER);
        preview.setVerticalAlignment(SwingConstants.CENTER);
        preview.setBorder(new EmptyBorder(12, 12, 12, 12));
        JScrollPane imageScroll = new JScrollPane(preview);
        imageScroll.setPreferredSize(new Dimension(540, 390));
        imageScroll.setBorder(BorderFactory.createLineBorder(LINE));

        JSlider zoom = new JSlider(60, 180, 100);
        zoom.setMajorTickSpacing(30);
        zoom.setMinorTickSpacing(10);
        zoom.setPaintTicks(true);
        zoom.setPaintLabels(true);
        JLabel zoomLabel = new JLabel("100%");
        zoom.addChangeListener(event -> {
            int percent = zoom.getValue();
            int width = Math.max(1, original.getWidth(null) * percent / 100);
            int height = Math.max(1, original.getHeight(null) * percent / 100);
            preview.setIcon(new ImageIcon(original.getScaledInstance(width, height, Image.SCALE_SMOOTH)));
            zoomLabel.setText(percent + "%");
        });
        zoom.setValue(100);
        preview.setIcon(new ImageIcon(original.getScaledInstance(
                Math.max(1, original.getWidth(null)), Math.max(1, original.getHeight(null)), Image.SCALE_SMOOTH)));

        JButton smaller = new JButton("−");
        JButton larger = new JButton("+");
        smaller.addActionListener(event -> zoom.setValue(Math.max(60, zoom.getValue() - 10)));
        larger.addActionListener(event -> zoom.setValue(Math.min(180, zoom.getValue() + 10)));
        JPanel scaleControls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        scaleControls.add(smaller);
        scaleControls.add(zoom);
        scaleControls.add(larger);
        scaleControls.add(zoomLabel);
        JPanel controls = new JPanel(new BorderLayout());
        controls.setBorder(new EmptyBorder(0, 14, 12, 14));
        controls.add(scaleControls, BorderLayout.CENTER);

        dialog.add(imageScroll, BorderLayout.CENTER);
        dialog.add(controls, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setSize(650, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void attachHover(Component component) {
        if (component instanceof ProductCard card) {
            card.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { card.setHovered(true); }
                @Override public void mouseExited(MouseEvent e) { card.setHovered(false); }
            });
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) attachHover(child);
        }
    }

    private void showToast(String message) {
        toast.setText("✓  " + message);
        if (toastTimer != null) toastTimer.stop();
        toastTimer = new Timer(3200, e -> toast.setText(" "));
        toastTimer.setRepeats(false);
        toastTimer.start();
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    @Override public void cartChanged(String note) {
        SwingUtilities.invokeLater(() -> {
            int count = 0;
            for (Cart.Line line : cart.getLines()) count += line.getQuantity();
            cartCount.setText(count > 99 ? "99+" : String.valueOf(count));
            if (note != null && !note.isBlank()) showToast(note);
        });
    }

    private void openCart() {
        if (cartFrame == null || !cartFrame.isDisplayable()) {
            cartFrame = new CartFrame(cart, out, username, new CartFrame.OrderReplyCallback() {
                @Override public void onOrderOk(String orderId) { requestOrderHistory(); }
                @Override public void onOrderFail(String reason) { showToast(reason); }
            });
        }
        cartFrame.setVisible(true);
        cartFrame.toFront();
    }

    private void openRepairGuides() {
        RepairGuidesFrame frame = new RepairGuidesFrame(items, cart);
        frame.setVisible(true);
        frame.toFront();
    }

    private void openRepairService() {
        Object[] options = {"Create a repair request", "View my requests", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
                "Choose how you would like FixIT to help.",
                "Repair service", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);
        if (choice == 0) createRepairRequest();
        else if (choice == 1) requestRepairTickets();
    }

    private void createRepairRequest() {
        JTextField device = new JTextField();
        JTextArea issue = new JTextArea(4, 24);
        issue.setLineWrap(true);
        issue.setWrapStyleWord(true);
        JComboBox<String> priority = new JComboBox<>(new String[]{"Standard", "Low", "High"});

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Device model"));
        form.add(device);
        form.add(new JLabel("Describe the issue"));
        form.add(new JScrollPane(issue));
        form.add(new JLabel("Priority"));
        form.add(priority);

        int result = JOptionPane.showConfirmDialog(this, form, "New repair request",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String model = device.getText().trim();
        String description = issue.getText().trim();
        if (model.isEmpty() || description.isEmpty()
                || model.length() > 100 || description.length() > 500) {
            JOptionPane.showMessageDialog(this,
                    "Enter a device model and an issue description (maximum 100 and 500 characters).",
                    "Check your details", JOptionPane.WARNING_MESSAGE);
            return;
        }
        synchronized (out) {
            out.println("TICKET_CREATE:" + Protocol.enc(model) + "|"
                    + Protocol.enc(description) + "|" + Protocol.enc((String) priority.getSelectedItem()));
        }
        showToast("Sending your repair request...");
    }

    private void requestRepairTickets() {
        synchronized (out) { out.println("GET_TICKETS"); }
        showToast("Loading your repair requests...");
    }

    private void showRepairTickets(String payload) {
        StringBuilder summary = new StringBuilder();
        if (payload == null || payload.isBlank()) {
            summary.append("You have no repair requests yet.");
        } else {
            for (String record : payload.split(";")) {
                if (record.isBlank()) continue;
                String[] fields = record.split("~", -1);
                if (fields.length != 6) continue;
                try {
                    summary.append("Ticket ").append(Protocol.dec(fields[0])).append("\n")
                            .append(Protocol.dec(fields[1])).append(" — ")
                            .append(fields[4]).append(" / ")
                            .append(Protocol.dec(fields[3])).append("\n")
                            .append(Protocol.dec(fields[2])).append("\n")
                            .append(Protocol.dec(fields[5])).append("\n\n");
                } catch (RuntimeException malformed) {
                    // Ignore malformed records; the server remains the source of truth.
                }
            }
            if (summary.length() == 0) summary.append("No readable repair requests were returned.");
        }
        JTextArea area = new JTextArea(summary.toString(), 12, 42);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "My repair requests", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openPartPassport() {
        if (partPassportFrame == null || !partPassportFrame.isDisplayable()) {
            String host = socket.getInetAddress() == null ? "127.0.0.1" : socket.getInetAddress().getHostAddress();
            partPassportFrame = new PartPassportFrame(out, host,
                    Integer.getInteger("fixit.passport.port", 2356));
        }
        partPassportFrame.setVisible(true);
        partPassportFrame.toFront();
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
            synchronized (out) { out.println("GET_ORDERS"); }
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
                            renderProducts(true);
                        });
                    } else if (line.startsWith("ORDER_OK:")) {
                        String orderId = line.substring("ORDER_OK:".length());
                        SwingUtilities.invokeLater(() -> {
                            if (cartFrame != null && cartFrame.isDisplayable()) cartFrame.onOrderOk(orderId);
                            showToast("Order confirmed: " + orderId);
                            requestOrderHistory();
                        });
                    } else if (line.startsWith("ORDER_FAIL:")) {
                        String reason = line.substring("ORDER_FAIL:".length());
                        SwingUtilities.invokeLater(() -> {
                            if (cartFrame != null && cartFrame.isDisplayable()) cartFrame.onOrderFail(reason);
                            else showToast("Order failed: " + reason);
                        });
                    } else if (line.startsWith("CANCEL_OK:")) {
                        String id = line.substring("CANCEL_OK:".length());
                        SwingUtilities.invokeLater(() -> {
                            showToast("Order cancelled: " + id);
                            requestOrderHistory();
                        });
                    } else if (line.startsWith("CANCEL_FAIL:")) {
                        String reason = line.substring("CANCEL_FAIL:".length());
                        SwingUtilities.invokeLater(() -> showToast("Cancellation failed: " + reason));
                    } else if (line.startsWith("ORDER_HISTORY:")) {
                        List<Order> freshOrders = new ArrayList<>();
                        String body = line.substring("ORDER_HISTORY:".length());
                        for (String part : body.split(";")) {
                            if (!part.isBlank()) {
                                try { freshOrders.add(Order.fromProtocol(part)); }
                                catch (RuntimeException malformed) {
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
                    } else if (line.startsWith("TICKET_OK:")) {
                        String ticketId = Protocol.dec(line.substring("TICKET_OK:".length()));
                        SwingUtilities.invokeLater(() -> {
                            showToast("Repair request created: " + ticketId);
                            requestRepairTickets();
                        });
                    } else if (line.startsWith("TICKET_FAIL:")) {
                        String reason = line.substring("TICKET_FAIL:".length());
                        SwingUtilities.invokeLater(() -> showToast("Repair request failed: " + reason));
                    } else if (line.startsWith("TICKETS:")) {
                        String payload = line.substring("TICKETS:".length());
                        SwingUtilities.invokeLater(() -> showRepairTickets(payload));
                    } else if (line.startsWith("PART_")) {
                        PartPassportFrame frame = partPassportFrame;
                        if (frame != null && frame.isDisplayable()) frame.onServerMessage(line);
                    } else if (line.startsWith("STATUS:")) {
                        String statusText = line.substring("STATUS:".length());
                        SwingUtilities.invokeLater(() -> {
                            connectionStatus.setText("●  " + statusText);
                            connectionStatus.setForeground(GOLD);
                        });
                    }
                }
                showDisconnected();
            } catch (IOException ex) { showDisconnected(); }
        }, "fixit-server-listener");
        listener.setDaemon(true);
        listener.start();
    }

    private void showDisconnected() {
        SwingUtilities.invokeLater(() -> {
            if (!isDisplayable()) return;
            connectionStatus.setText("●  Disconnected");
            connectionStatus.setForeground(new Color(255, 160, 150));
            showToast("Server connection lost. Please reconnect.");
        });
    }

    /**
     * Makes the product grid follow the viewport width instead of its children,
     * preventing horizontal scrolling while allowing the column count to adapt.
     */
    private static final class ResponsiveProductGrid extends JPanel implements Scrollable {
        ResponsiveProductGrid() {
            super(new GridLayout(0, 3, 18, 18));
        }

        @Override public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(720, 480);
        }

        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 22;
        }

        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(visibleRect.height - 22, 22);
        }

        @Override public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** Circular quantity badge paired with a clear basket icon. */
    private static final class CartCountBadge extends JLabel {
        CartCountBadge() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setForeground(NAVY);
            setFont(new Font("SansSerif", Font.BOLD, 10));
            setPreferredSize(new Dimension(21, 21));
            setMinimumSize(new Dimension(21, 21));
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(GOLD);
            g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /** Simple line-art shopping basket icon for the storefront header. */
    private static final class CartIcon implements Icon {
        @Override public int getIconWidth() { return 21; }
        @Override public int getIconHeight() { return 21; }
        @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(GOLD);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(x + 3, y + 5, x + 6, y + 5);
            g.drawLine(x + 6, y + 5, x + 8, y + 15);
            g.drawLine(x + 8, y + 15, x + 17, y + 15);
            g.drawLine(x + 17, y + 15, x + 19, y + 8);
            g.drawLine(x + 7, y + 8, x + 19, y + 8);
            g.drawLine(x + 10, y + 8, x + 11, y + 13);
            g.drawLine(x + 15, y + 8, x + 14, y + 13);
            g.drawOval(x + 9, y + 17, 2, 2);
            g.drawOval(x + 16, y + 17, 2, 2);
            g.dispose();
        }
    }

    /** Dark gradient hero with a restrained decorative tool-inspired motif. */
    private static final class HeroPanel extends JPanel {
        HeroPanel() { setOpaque(false); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.setPaint(new GradientPaint(0, 0, NAVY, w, h, NAVY_2));
            g.fill(new RoundRectangle2D.Float(0, 0, w, h, 22, 22));
            g.setColor(new Color(255, 255, 255, 12));
            for (int i = 0; i < 5; i++) {
                int d = 80 + i * 42;
                g.drawOval(w - 235 - i * 20, h / 2 - d / 2, d, d);
            }
            g.setColor(new Color(245, 174, 55, 24));
            g.fillOval(w - 190, h / 2 - 58, 116, 116);
            g.setColor(new Color(245, 174, 55, 100));
            g.setStroke(new BasicStroke(1.4f));
            g.drawOval(w - 190, h / 2 - 58, 116, 116);
            g.setColor(new Color(255, 255, 255, 225));
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString("FIX", w - 155, h / 2 - 3);
            g.setColor(new Color(245, 174, 55));
            g.setFont(new Font("SansSerif", Font.BOLD, 8));
            g.drawString("BUILD  •  RESTORE", w - 168, h / 2 + 15);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /** Rounded white card with subtle shadow, hover lift illusion and fade-in. */
    private static final class ProductCard extends JPanel {
        private float alpha = 0.12f;
        private boolean hovered;
        private final Timer entrance;

        ProductCard(boolean animate, int index) {
            setOpaque(false);
            entrance = new Timer(18, e -> {
                alpha = Math.min(1f, alpha + 0.14f);
                repaint();
                if (alpha >= 1f) entranceStop();
            });
            if (animate) {
                entrance.setInitialDelay(Math.min(index * 45, 360));
                entrance.start();
            } else {
                alpha = 1f;
            }
        }

        private void entranceStop() { entrance.stop(); }

        void setHovered(boolean value) {
            hovered = value;
            repaint();
        }

        @Override public void paint(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setComposite(AlphaComposite.SrcOver.derive(alpha));
            super.paint(g);
            g.dispose();
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int lift = hovered ? 3 : 0;
            g.setColor(new Color(20, 34, 48, hovered ? 28 : 13));
            g.fillRoundRect(1, 5 - lift, getWidth() - 3, getHeight() - 7, 17, 17);
            g.setColor(WHITE);
            g.fillRoundRect(1, 1 - lift, getWidth() - 3, getHeight() - 8, 17, 17);
            g.setColor(hovered ? new Color(238, 194, 116) : LINE);
            g.setStroke(new BasicStroke(hovered ? 1.35f : 1f));
            g.drawRoundRect(1, 1 - lift, getWidth() - 3, getHeight() - 8, 17, 17);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /** Lightweight generated artwork for products without dedicated image assets. */
    private static final class CategoryArtwork implements Icon {
        private final String category;
        private final String name;
        CategoryArtwork(String category, String name) {
            this.category = category;
            this.name = name;
        }
        @Override public int getIconWidth() { return 112; }
        @Override public int getIconHeight() { return 96; }
        @Override public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(230, 235, 239));
            g.fillOval(x + 13, y + 8, 86, 78);
            g.setColor(new Color(245, 174, 55, 55));
            g.fillOval(x + 26, y + 19, 60, 56);
            g.setColor(NAVY_2);
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (category.equals(Inventory.CAT_REPAIR)) {
                String tool = name.toLowerCase(java.util.Locale.ROOT);
                if (tool.contains("screwdriver")) {
                    g.drawLine(x + 43, y + 65, x + 69, y + 39);
                    g.drawRoundRect(x + 62, y + 24, 22, 15, 7, 7);
                    g.drawLine(x + 39, y + 69, x + 34, y + 74);
                } else if (tool.contains("wrist strap")) {
                    g.drawOval(x + 34, y + 26, 44, 44);
                    g.drawOval(x + 46, y + 38, 20, 20);
                    g.drawLine(x + 72, y + 58, x + 84, y + 70);
                } else if (tool.contains("mat")) {
                    g.drawRoundRect(x + 25, y + 30, 62, 39, 5, 5);
                    g.drawLine(x + 35, y + 40, x + 77, y + 40);
                    g.drawOval(x + 52, y + 51, 8, 8);
                } else if (tool.contains("spudger")) {
                    g.drawLine(x + 34, y + 65, x + 75, y + 31);
                    g.drawLine(x + 72, y + 29, x + 82, y + 27);
                    g.drawLine(x + 34, y + 65, x + 29, y + 73);
                    g.drawLine(x + 48, y + 53, x + 55, y + 61);
                } else if (tool.contains("tray")) {
                    g.drawRoundRect(x + 27, y + 31, 58, 39, 6, 6);
                    g.drawOval(x + 40, y + 42, 10, 10);
                    g.drawOval(x + 61, y + 48, 9, 9);
                } else if (tool.contains("multimeter")) {
                    g.drawRoundRect(x + 38, y + 20, 38, 56, 6, 6);
                    g.drawRoundRect(x + 44, y + 28, 26, 13, 2, 2);
                    g.drawOval(x + 49, y + 48, 16, 16);
                } else if (tool.contains("crimping")) {
                    g.drawLine(x + 43, y + 67, x + 68, y + 39);
                    g.drawLine(x + 68, y + 39, x + 79, y + 26);
                    g.drawLine(x + 43, y + 67, x + 29, y + 78);
                    g.drawLine(x + 68, y + 39, x + 84, y + 47);
                } else if (tool.contains("tester")) {
                    g.drawRoundRect(x + 32, y + 27, 48, 46, 6, 6);
                    g.drawRoundRect(x + 43, y + 35, 26, 12, 2, 2);
                    g.drawLine(x + 43, y + 57, x + 69, y + 57);
                } else if (tool.contains("paste")) {
                    g.drawRoundRect(x + 43, y + 23, 28, 47, 5, 5);
                    g.drawLine(x + 49, y + 23, x + 65, y + 23);
                    g.drawLine(x + 49, y + 37, x + 65, y + 37);
                } else if (tool.contains("duster")) {
                    g.drawRoundRect(x + 40, y + 29, 30, 43, 8, 8);
                    g.drawLine(x + 55, y + 29, x + 55, y + 18);
                    g.drawLine(x + 55, y + 18, x + 77, y + 18);
                    g.drawLine(x + 77, y + 18, x + 83, y + 13);
                } else {
                    g.drawLine(x + 40, y + 65, x + 70, y + 34);
                    g.drawLine(x + 63, y + 29, x + 77, y + 43);
                }
            } else if (category.equals(Inventory.CAT_NET)) {
                g.drawRoundRect(x + 34, y + 29, 44, 36, 6, 6);
                g.drawLine(x + 42, y + 23, x + 42, y + 29);
                g.drawLine(x + 56, y + 23, x + 56, y + 29);
                g.drawLine(x + 70, y + 23, x + 70, y + 29);
            } else {
                g.drawRoundRect(x + 34, y + 29, 44, 36, 6, 6);
                g.drawLine(x + 45, y + 40, x + 67, y + 40);
                g.drawLine(x + 45, y + 50, x + 61, y + 50);
            }
            g.dispose();
        }
    }
}
