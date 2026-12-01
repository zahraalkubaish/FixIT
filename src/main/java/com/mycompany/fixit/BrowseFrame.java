
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.fixit;

/**
 *
 * @author dmalw
 */
public class BrowseFrame extends javax.swing.JFrame {
    
private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(BrowseFrame.class.getName());

private java.net.Socket socket;
private java.io.BufferedReader in;
private java.io.PrintWriter out;
private java.util.List<Item> items;
//new
private final java.util.List<Order> orderHistory = new java.util.ArrayList<>();
// --- CART (added) ---
private final Cart cart = new Cart();
private CartFrame cartFrame;
private OrderHistoryFrame orderHistoryFrame;
private String username;
 
public BrowseFrame(java.net.Socket socket, java.io.BufferedReader in,
                       java.io.PrintWriter out, java.util.List<Item> items, String username) {
        this();
        this.socket = socket;
        this.in = in;
        this.out = out;
        this.items = items;
        this.username = username;
        updateStockLabels();
        startStockListener();   // CART: live stock updates from the server
    }
    /**
     * Creates new form BrowseFrame
     */
    public BrowseFrame() {
        initComponents();
        for (javax.swing.JTextField field : new javax.swing.JTextField[]{
    jTextField1, jTextField2, jTextField3,
    jTextField4, jTextField5, jTextField6,
    jTextField7, jTextField8, jTextField9
}) {
    field.addFocusListener(new java.awt.event.FocusAdapter() {
        @Override
        public void focusGained(java.awt.event.FocusEvent evt) {
            if (field.getText().equals("Quantity")) {
                field.setText("");
            }
        }

        @Override
        public void focusLost(java.awt.event.FocusEvent evt) {
            if (field.getText().isEmpty()) {
                field.setText("Quantity");
            }
        }
    });
}
        jButton2.addActionListener(e -> openCart());   // CART button
        jButton1.addActionListener(e -> openOrderHistory());
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        ComputerPartsSectionPanel.setVisible(false);
        NetWorkingSectionPanel.setVisible(false);
        AccessoriesSectionPanel.setVisible(false);
    }
 private void updateStockLabels() {
        if (items == null) return;
        for (Item it : items) {
            String stock = "Stock :  " + it.getQuantity() + "  |  " + it.getPrice() + " SAR";
            boolean available = it.getQuantity() > 0;   
            switch (it.getName()) {
                case "SSD 512GB" -> {
                    jLabel5.setText(stock);
                    setImage(jLabel3, it.getImagePath());
                    jTextField1.setEnabled(available);          
                    Computer_ADDGPU_Button.setEnabled(available); 
                }
                case "Laptop Battery" -> {
                    jLabel8.setText(stock);
                    setImage(jLabel6, it.getImagePath());
                    jTextField2.setEnabled(available);          
                    Computer_ADDBattery_Button.setEnabled(available); 
                }
                case "RAM 16GB" -> {
                    jLabel11.setText(stock);
                    setImage(jLabel9, it.getImagePath());
                    jTextField3.setEnabled(available);          
                    Computer_ADDRAM_Button.setEnabled(available); 
                }
                case "Router" -> {
                    jLabel15.setText(stock);
                    setImage(jLabel13, it.getImagePath());
                    jTextField4.setEnabled(available);          
                    Networking_ADDRouter_Button.setEnabled(available); 
                }
                case "Network Adapter" -> {
                    jLabel18.setText(stock);
                    setImage(jLabel16, it.getImagePath());
                    jTextField5.setEnabled(available);          
                    Networking_ADDSwitch_Button.setEnabled(available); 
                }
                case "Ethernet Cable" -> {
                    jLabel21.setText(stock);
                    setImage(jLabel19, it.getImagePath());
                    jTextField6.setEnabled(available);          
                    NetworkingADD_LANcableButton.setEnabled(available); 
                }
                case "Charger" -> {
                    jLabel25.setText(stock);
                    setImage(jLabel23, it.getImagePath());
                    jTextField7.setEnabled(available);          
                    Accessories_ADDHeadset_Button.setEnabled(available); 
                }
                case "Keyboard" -> {
                    jLabel28.setText(stock);
                    setImage(jLabel26, it.getImagePath());
                    jTextField8.setEnabled(available);          
                    Accessories_ADDKeyboard_Button.setEnabled(available); 
                }
                case "Mouse" -> {
                    jLabel31.setText(stock);
                    setImage(jLabel29, it.getImagePath());
                    jTextField9.setEnabled(available);          
                    Accessories_ADDMouse_Button.setEnabled(available); 
                }
                default -> { }
            }
        }
    }

// --- CART (added): helpers ---
private Item findItem(String name) {
    if (items == null) return null;
    for (Item it : items) if (it.getName().equals(name)) return it;
    return null;
}

private void addToCart(String itemName, javax.swing.JTextField qtyField) {
    Item item = findItem(itemName);
    if (item == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Item data is not loaded yet.");
        return;
    }
    int qty;
    try {
        qty = Integer.parseInt(qtyField.getText().trim());
    } catch (NumberFormatException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please enter a valid quantity.");
        return;
    }
    int added = cart.addItem(item, qty);
    if (added == 0) {
        javax.swing.JOptionPane.showMessageDialog(this,
                "Invalid quantity, or no more stock available for " + itemName + ".");
    } else if (added < qty) {
        javax.swing.JOptionPane.showMessageDialog(this,
                "Only " + added + " added (stock limit).");
    }
}


private void openCart() { 
        if (cartFrame == null || !cartFrame.isDisplayable()) {
            cartFrame = new CartFrame(cart, out, username, new CartFrame.OrderReplyCallback() {
                @Override public void onOrderOk(String orderId)   { handleOrderOk(orderId); }
                @Override public void onOrderFail(String reason)  { /* CartFrame shows it */ }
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
        // Ask the server for the freshest order list.
        if (out != null) out.println("GET_ORDERS");
    }
 
 private void handleOrderOk(String orderId) {
        if (out != null) out.println("GET_ORDERS");
    }

  private void startStockListener() {
        if (in == null) return;
        Thread t = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.startsWith("STOCK:")) {
                        java.util.List<Item> fresh = Inventory.parseProtocolString(line);
                        cart.onStockUpdate(fresh);
                        javax.swing.SwingUtilities.invokeLater(() -> {
                            items = fresh;
                            updateStockLabels();
                        });
                    }
                    // Function 4 reply
                    else if (line.startsWith("ORDER_OK:")) {
                        String orderId = line.substring("ORDER_OK:".length());
                        javax.swing.SwingUtilities.invokeLater(() -> {
                            if (cartFrame != null && cartFrame.isDisplayable()) {
                                cartFrame.onOrderOk(orderId);
                            }
                            handleOrderOk(orderId);
                        });
                    }
                    //  Function 4 reply
                    else if (line.startsWith("ORDER_FAIL:")) {
                        String reason = line.substring("ORDER_FAIL:".length());
                        javax.swing.SwingUtilities.invokeLater(() -> {
                            if (cartFrame != null && cartFrame.isDisplayable()) {
                                cartFrame.onOrderFail(reason);
                            }
                        });
                    }
                    //  Function 7 reply (cancellation confirmed)
                    else if (line.startsWith("CANCEL_OK:")) {
                        String orderId = line.substring("CANCEL_OK:".length());
                        javax.swing.SwingUtilities.invokeLater(() ->
                            javax.swing.JOptionPane.showMessageDialog(this,
                                "Order cancelled: " + orderId));
                    }
                    else if (line.startsWith("CANCEL_FAIL:")) {
                        String reason = line.substring("CANCEL_FAIL:".length());
                        javax.swing.SwingUtilities.invokeLater(() ->
                            javax.swing.JOptionPane.showMessageDialog(this,
                                "Cancellation failed: " + reason,
                                "Cancel", javax.swing.JOptionPane.WARNING_MESSAGE));
                    }
                    //  Functions 6 / 7: server-pushed order history.
                    else if (line.startsWith("ORDER_HISTORY:")) {
                        String body = line.substring("ORDER_HISTORY:".length());
                        java.util.List<Order> freshOrders = new java.util.ArrayList<>();
                        for (String part : body.split(";")) {
                            if (!part.trim().isEmpty()) {
                                freshOrders.add(Order.fromProtocol(part));
                            }
                        }
                        javax.swing.SwingUtilities.invokeLater(() -> {
                            orderHistory.clear();
                            orderHistory.addAll(freshOrders);
                            if (orderHistoryFrame != null && orderHistoryFrame.isDisplayable()) {
                                orderHistoryFrame.refreshFromServer(freshOrders);
                            }
                        });
                    }
                    // Phase 2: handle other server replies here
                }
            } catch (java.io.IOException e) {
                // connection closed
            }
        }, "server-listener");
        t.setDaemon(true);
        t.start();
    }


private void setImage(javax.swing.JLabel label, String imagePath) {
    java.awt.image.BufferedImage original = ProductImages.load(imagePath);
    label.setText("");
    label.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    if (original == null) {
        label.setIcon(ProductImages.fallbackIcon(imagePath, 80));
        label.setToolTipText("Illustrated preview: " + imagePath);
        return;
    }
    double scale = Math.min(80.0 / original.getWidth(), 80.0 / original.getHeight());
    int width = Math.max(1, (int) Math.round(original.getWidth() * scale));
    int height = Math.max(1, (int) Math.round(original.getHeight() * scale));
    java.awt.Image scaled = original.getScaledInstance(width, height, java.awt.Image.SCALE_SMOOTH);
    label.setIcon(new javax.swing.ImageIcon(scaled));
    label.setToolTipText(imagePath);
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        NetworkingButton = new javax.swing.JButton();
        AccessoriesButton = new javax.swing.JButton();
        ComputerPartsButton = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        NetWorkingSectionPanel = new javax.swing.JPanel();
        NetworkingSectionHeaderLabel = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        Networking_ADDRouter_Button = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        Networking_ADDSwitch_Button = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        NetworkingADD_LANcableButton = new javax.swing.JButton();
        AccessoriesSectionPanel = new javax.swing.JPanel();
        AccessoriesSectionHeaderLabel = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jTextField7 = new javax.swing.JTextField();
        Accessories_ADDHeadset_Button = new javax.swing.JButton();
        jPanel13 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jTextField8 = new javax.swing.JTextField();
        Accessories_ADDKeyboard_Button = new javax.swing.JButton();
        jPanel14 = new javax.swing.JPanel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jTextField9 = new javax.swing.JTextField();
        Accessories_ADDMouse_Button = new javax.swing.JButton();
        ComputerPartsSectionPanel = new javax.swing.JPanel();
        ComputerPartsSectionHeaderLabel = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        Computer_ADDGPU_Button = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        Computer_ADDBattery_Button = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        Computer_ADDRAM_Button = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(47, 62, 78));

        NetworkingButton.setBackground(new java.awt.Color(243, 243, 243));
        NetworkingButton.setFont(new java.awt.Font("Segoe UI Variable", 1, 14)); // NOI18N
        NetworkingButton.setForeground(new java.awt.Color(47, 62, 78));
        NetworkingButton.setText("Networking");
        NetworkingButton.addActionListener(this::NetworkingButtonActionPerformed);

        AccessoriesButton.setBackground(new java.awt.Color(243, 243, 243));
        AccessoriesButton.setFont(new java.awt.Font("Segoe UI Variable", 1, 14)); // NOI18N
        AccessoriesButton.setForeground(new java.awt.Color(47, 62, 78));
        AccessoriesButton.setText("Accessories");
        AccessoriesButton.addActionListener(this::AccessoriesButtonActionPerformed);

        ComputerPartsButton.setBackground(new java.awt.Color(243, 243, 243));
        ComputerPartsButton.setFont(new java.awt.Font("Segoe UI Variable", 1, 14)); // NOI18N
        ComputerPartsButton.setForeground(new java.awt.Color(47, 62, 78));
        ComputerPartsButton.setText("Computer Parts");
        ComputerPartsButton.addActionListener(this::ComputerPartsButtonActionPerformed);

        jButton1.setBackground(new java.awt.Color(245, 166, 35));
        jButton1.setFont(new java.awt.Font("Segoe UI Variable", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(47, 62, 78));
        jButton1.setText("Order History");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setBackground(new java.awt.Color(243, 243, 243));
        jButton2.setFont(new java.awt.Font("Segoe UI Variable", 1, 14)); // NOI18N
        jButton2.setText("Cart");

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/fixit/images/fixit_logo_side.png"))); // NOI18N
        jLabel1.setText("jLabel1");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(27, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(66, 66, 66))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(88, 88, 88))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(ComputerPartsButton, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(AccessoriesButton, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(NetworkingButton, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(14, 14, 14))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(ComputerPartsButton, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(NetworkingButton, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(AccessoriesButton, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 91, Short.MAX_VALUE)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45))
        );

        jPanel2.setBackground(new java.awt.Color(47, 62, 78));

        NetWorkingSectionPanel.setBackground(new java.awt.Color(47, 62, 78));

        NetworkingSectionHeaderLabel.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        NetworkingSectionHeaderLabel.setForeground(new java.awt.Color(245, 166, 35));
        NetworkingSectionHeaderLabel.setText("Networking Section ");

        jPanel9.setBackground(new java.awt.Color(244, 246, 248));

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel13.setText("[ image ]");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(47, 62, 78));
        jLabel14.setText("  Router");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 153, 0));
        jLabel15.setText("Stock :  26");

        jTextField4.setText("Quantity");
        jTextField4.addActionListener(this::jTextField4ActionPerformed);

        Networking_ADDRouter_Button.setBackground(new java.awt.Color(245, 166, 35));
        Networking_ADDRouter_Button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Networking_ADDRouter_Button.setForeground(new java.awt.Color(47, 62, 78));
        Networking_ADDRouter_Button.setText("add");
        Networking_ADDRouter_Button.addActionListener(this::Networking_ADDRouter_ButtonActionPerformed);

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel9Layout.createSequentialGroup()
                            .addGap(52, 52, 52)
                            .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(Networking_ADDRouter_Button, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel9Layout.createSequentialGroup()
                            .addGap(84, 84, 84)
                            .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel9Layout.createSequentialGroup()
                            .addGap(65, 65, 65)
                            .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Networking_ADDRouter_Button))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jPanel10.setBackground(new java.awt.Color(244, 246, 248));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel16.setText("[ image ]");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(47, 62, 78));
        jLabel17.setText("Network Adapter");

        jLabel18.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(0, 153, 0));
        jLabel18.setText("Stock :  42");

        jTextField5.setText("Quantity");
        jTextField5.addActionListener(this::jTextField5ActionPerformed);

        Networking_ADDSwitch_Button.setBackground(new java.awt.Color(245, 166, 35));
        Networking_ADDSwitch_Button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Networking_ADDSwitch_Button.setForeground(new java.awt.Color(47, 62, 78));
        Networking_ADDSwitch_Button.setText("add");
        Networking_ADDSwitch_Button.addActionListener(this::Networking_ADDSwitch_ButtonActionPerformed);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel10Layout.createSequentialGroup()
                            .addGap(52, 52, 52)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(Networking_ADDSwitch_Button, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel10Layout.createSequentialGroup()
                            .addGap(64, 64, 64)
                            .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel17)))))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Networking_ADDSwitch_Button))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jPanel11.setBackground(new java.awt.Color(244, 246, 248));

        jLabel19.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel19.setText("[ image ]");

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(47, 62, 78));
        jLabel20.setText("Ethernet Cable");

        jLabel21.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(0, 153, 0));
        jLabel21.setText("Stock :  32");

        jTextField6.setText("Quantity");
        jTextField6.addActionListener(this::jTextField6ActionPerformed);

        NetworkingADD_LANcableButton.setBackground(new java.awt.Color(245, 166, 35));
        NetworkingADD_LANcableButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        NetworkingADD_LANcableButton.setForeground(new java.awt.Color(47, 62, 78));
        NetworkingADD_LANcableButton.setText("add");
        NetworkingADD_LANcableButton.addActionListener(this::NetworkingADD_LANcableButtonActionPerformed);

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel11Layout.createSequentialGroup()
                            .addGap(52, 52, 52)
                            .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(NetworkingADD_LANcableButton, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel11Layout.createSequentialGroup()
                            .addGap(61, 61, 61)
                            .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel20)))))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel21)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(NetworkingADD_LANcableButton))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout NetWorkingSectionPanelLayout = new javax.swing.GroupLayout(NetWorkingSectionPanel);
        NetWorkingSectionPanel.setLayout(NetWorkingSectionPanelLayout);
        NetWorkingSectionPanelLayout.setHorizontalGroup(
            NetWorkingSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, NetWorkingSectionPanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(NetworkingSectionHeaderLabel)
                .addGap(175, 175, 175))
            .addGroup(NetWorkingSectionPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(NetWorkingSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE))
        );
        NetWorkingSectionPanelLayout.setVerticalGroup(
            NetWorkingSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(NetWorkingSectionPanelLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(NetWorkingSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(NetWorkingSectionPanelLayout.createSequentialGroup()
                        .addComponent(NetworkingSectionHeaderLabel)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );

        AccessoriesSectionPanel.setBackground(new java.awt.Color(47, 62, 78));

        AccessoriesSectionHeaderLabel.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        AccessoriesSectionHeaderLabel.setForeground(new java.awt.Color(245, 166, 35));
        AccessoriesSectionHeaderLabel.setText("Accessories Section ");

        jPanel12.setBackground(new java.awt.Color(244, 246, 248));

        jLabel23.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel23.setText("[ image ]");

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(47, 62, 78));
        jLabel24.setText("Charger");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(0, 153, 0));
        jLabel25.setText("Stock :  35");

        jTextField7.setText("Quantity");
        jTextField7.addActionListener(this::jTextField7ActionPerformed);

        Accessories_ADDHeadset_Button.setBackground(new java.awt.Color(245, 166, 35));
        Accessories_ADDHeadset_Button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Accessories_ADDHeadset_Button.setForeground(new java.awt.Color(47, 62, 78));
        Accessories_ADDHeadset_Button.setText("add");
        Accessories_ADDHeadset_Button.addActionListener(this::Accessories_ADDHeadset_ButtonActionPerformed);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addGap(84, 84, 84)
                        .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addGap(52, 52, 52)
                        .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel12Layout.createSequentialGroup()
                                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(Accessories_ADDHeadset_Button, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel24)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel25)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Accessories_ADDHeadset_Button))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jPanel13.setBackground(new java.awt.Color(244, 246, 248));

        jLabel26.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel26.setText("[ image ]");

        jLabel27.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(47, 62, 78));
        jLabel27.setText("Keyboard");

        jLabel28.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(0, 153, 0));
        jLabel28.setText("Stock :  24");

        jTextField8.setText("Quantity");
        jTextField8.addActionListener(this::jTextField8ActionPerformed);

        Accessories_ADDKeyboard_Button.setBackground(new java.awt.Color(245, 166, 35));
        Accessories_ADDKeyboard_Button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Accessories_ADDKeyboard_Button.setForeground(new java.awt.Color(47, 62, 78));
        Accessories_ADDKeyboard_Button.setText("add");
        Accessories_ADDKeyboard_Button.addActionListener(this::Accessories_ADDKeyboard_ButtonActionPerformed);

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel13Layout.createSequentialGroup()
                            .addGap(52, 52, 52)
                            .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(Accessories_ADDKeyboard_Button, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel13Layout.createSequentialGroup()
                            .addGap(84, 84, 84)
                            .addComponent(jLabel27))
                        .addGroup(jPanel13Layout.createSequentialGroup()
                            .addGap(64, 64, 64)
                            .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel27)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel28)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Accessories_ADDKeyboard_Button))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jPanel14.setBackground(new java.awt.Color(244, 246, 248));

        jLabel29.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel29.setText("[ image ]");

        jLabel30.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(47, 62, 78));
        jLabel30.setText("Mouse");

        jLabel31.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(0, 153, 0));
        jLabel31.setText("Stock :  63");

        jTextField9.setText("Quantity");
        jTextField9.addActionListener(this::jTextField9ActionPerformed);

        Accessories_ADDMouse_Button.setBackground(new java.awt.Color(245, 166, 35));
        Accessories_ADDMouse_Button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Accessories_ADDMouse_Button.setForeground(new java.awt.Color(47, 62, 78));
        Accessories_ADDMouse_Button.setText("add");
        Accessories_ADDMouse_Button.addActionListener(this::Accessories_ADDMouse_ButtonActionPerformed);

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel14Layout.createSequentialGroup()
                            .addGap(52, 52, 52)
                            .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(Accessories_ADDMouse_Button, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel14Layout.createSequentialGroup()
                            .addGap(95, 95, 95)
                            .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel14Layout.createSequentialGroup()
                            .addGap(65, 65, 65)
                            .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel30)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel31)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Accessories_ADDMouse_Button))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout AccessoriesSectionPanelLayout = new javax.swing.GroupLayout(AccessoriesSectionPanel);
        AccessoriesSectionPanel.setLayout(AccessoriesSectionPanelLayout);
        AccessoriesSectionPanelLayout.setHorizontalGroup(
            AccessoriesSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AccessoriesSectionPanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(AccessoriesSectionHeaderLabel)
                .addGap(174, 174, 174))
            .addGroup(AccessoriesSectionPanelLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(AccessoriesSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        AccessoriesSectionPanelLayout.setVerticalGroup(
            AccessoriesSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AccessoriesSectionPanelLayout.createSequentialGroup()
                .addGroup(AccessoriesSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AccessoriesSectionPanelLayout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(AccessoriesSectionHeaderLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 24, Short.MAX_VALUE)
                        .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(AccessoriesSectionPanelLayout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        ComputerPartsSectionPanel.setBackground(new java.awt.Color(47, 62, 78));

        ComputerPartsSectionHeaderLabel.setFont(new java.awt.Font("Segoe UI Variable", 1, 18)); // NOI18N
        ComputerPartsSectionHeaderLabel.setForeground(new java.awt.Color(245, 166, 35));
        ComputerPartsSectionHeaderLabel.setText("Computer Parts Section ");

        jPanel6.setBackground(new java.awt.Color(244, 246, 248));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel3.setText("[ image ]");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(47, 62, 78));
        jLabel4.setText("SSD 512GB");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 153, 0));
        jLabel5.setText("Stock :  30");

        jTextField1.setText("Quantity");
        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        Computer_ADDGPU_Button.setBackground(new java.awt.Color(245, 166, 35));
        Computer_ADDGPU_Button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Computer_ADDGPU_Button.setForeground(new java.awt.Color(47, 62, 78));
        Computer_ADDGPU_Button.setText("add");
        Computer_ADDGPU_Button.addActionListener(this::Computer_ADDGPU_ButtonActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel6Layout.createSequentialGroup()
                            .addGap(52, 52, 52)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(Computer_ADDGPU_Button, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel6Layout.createSequentialGroup()
                            .addGap(84, 84, 84)
                            .addComponent(jLabel4))
                        .addGroup(jPanel6Layout.createSequentialGroup()
                            .addGap(62, 62, 62)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Computer_ADDGPU_Button))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(244, 246, 248));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel6.setText("[ image ]");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(47, 62, 78));
        jLabel7.setText("Laptop Battery");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 153, 0));
        jLabel8.setText("Stock :  55");

        jTextField2.setText("Quantity");
        jTextField2.addActionListener(this::jTextField2ActionPerformed);

        Computer_ADDBattery_Button.setBackground(new java.awt.Color(245, 166, 35));
        Computer_ADDBattery_Button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Computer_ADDBattery_Button.setForeground(new java.awt.Color(47, 62, 78));
        Computer_ADDBattery_Button.setText("add");
        Computer_ADDBattery_Button.addActionListener(this::Computer_ADDBattery_ButtonActionPerformed);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel7Layout.createSequentialGroup()
                            .addGap(52, 52, 52)
                            .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(Computer_ADDBattery_Button, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel7Layout.createSequentialGroup()
                            .addGap(62, 62, 62)
                            .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel7)))))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Computer_ADDBattery_Button))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jPanel8.setBackground(new java.awt.Color(244, 246, 248));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel9.setText("[ image ]");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(47, 62, 78));
        jLabel10.setText("RAM 16GB");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 153, 0));
        jLabel11.setText("Stock :  15");

        jTextField3.setText("Quantity");
        jTextField3.addActionListener(this::jTextField3ActionPerformed);

        Computer_ADDRAM_Button.setBackground(new java.awt.Color(245, 166, 35));
        Computer_ADDRAM_Button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Computer_ADDRAM_Button.setForeground(new java.awt.Color(47, 62, 78));
        Computer_ADDRAM_Button.setText("add");
        Computer_ADDRAM_Button.addActionListener(this::Computer_ADDRAM_ButtonActionPerformed);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel8Layout.createSequentialGroup()
                            .addGap(52, 52, 52)
                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(Computer_ADDRAM_Button, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel8Layout.createSequentialGroup()
                            .addGap(83, 83, 83)
                            .addComponent(jLabel10)))
                    .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Computer_ADDRAM_Button))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout ComputerPartsSectionPanelLayout = new javax.swing.GroupLayout(ComputerPartsSectionPanel);
        ComputerPartsSectionPanel.setLayout(ComputerPartsSectionPanelLayout);
        ComputerPartsSectionPanelLayout.setHorizontalGroup(
            ComputerPartsSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ComputerPartsSectionPanelLayout.createSequentialGroup()
                .addGroup(ComputerPartsSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ComputerPartsSectionPanelLayout.createSequentialGroup()
                        .addGap(153, 153, 153)
                        .addComponent(ComputerPartsSectionHeaderLabel))
                    .addGroup(ComputerPartsSectionPanelLayout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(ComputerPartsSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(13, Short.MAX_VALUE))
        );
        ComputerPartsSectionPanelLayout.setVerticalGroup(
            ComputerPartsSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ComputerPartsSectionPanelLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(ComputerPartsSectionHeaderLabel)
                .addGap(18, 18, 18)
                .addGroup(ComputerPartsSectionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 524, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(NetWorkingSectionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(AccessoriesSectionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(ComputerPartsSectionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(NetWorkingSectionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(AccessoriesSectionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(ComputerPartsSectionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ComputerPartsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ComputerPartsButtonActionPerformed
ComputerPartsSectionPanel.setVisible(true);
NetWorkingSectionPanel.setVisible(false);
AccessoriesSectionPanel.setVisible(false);
    }//GEN-LAST:event_ComputerPartsButtonActionPerformed

    private void NetworkingButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NetworkingButtonActionPerformed
ComputerPartsSectionPanel.setVisible(false);
NetWorkingSectionPanel.setVisible(true);
AccessoriesSectionPanel.setVisible(false);    }//GEN-LAST:event_NetworkingButtonActionPerformed

    private void AccessoriesButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AccessoriesButtonActionPerformed
ComputerPartsSectionPanel.setVisible(false);
NetWorkingSectionPanel.setVisible(false);
AccessoriesSectionPanel.setVisible(true);    }//GEN-LAST:event_AccessoriesButtonActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void Computer_ADDGPU_ButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Computer_ADDGPU_ButtonActionPerformed
        addToCart("SSD 512GB", jTextField1);
    }//GEN-LAST:event_Computer_ADDGPU_ButtonActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void Computer_ADDBattery_ButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Computer_ADDBattery_ButtonActionPerformed
        addToCart("Laptop Battery", jTextField2);
    }//GEN-LAST:event_Computer_ADDBattery_ButtonActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void Computer_ADDRAM_ButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Computer_ADDRAM_ButtonActionPerformed
        addToCart("RAM 16GB", jTextField3);
    }//GEN-LAST:event_Computer_ADDRAM_ButtonActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void Networking_ADDRouter_ButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Networking_ADDRouter_ButtonActionPerformed
        addToCart("Router", jTextField4);
    }//GEN-LAST:event_Networking_ADDRouter_ButtonActionPerformed

    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField5ActionPerformed

    private void Networking_ADDSwitch_ButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Networking_ADDSwitch_ButtonActionPerformed
        addToCart("Network Adapter", jTextField5);
    }//GEN-LAST:event_Networking_ADDSwitch_ButtonActionPerformed

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField6ActionPerformed

    private void NetworkingADD_LANcableButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NetworkingADD_LANcableButtonActionPerformed
        addToCart("Ethernet Cable", jTextField6);
    }//GEN-LAST:event_NetworkingADD_LANcableButtonActionPerformed

    private void jTextField7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField7ActionPerformed

    private void Accessories_ADDHeadset_ButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Accessories_ADDHeadset_ButtonActionPerformed
        addToCart("Charger", jTextField7);
    }//GEN-LAST:event_Accessories_ADDHeadset_ButtonActionPerformed

    private void jTextField8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField8ActionPerformed

    private void Accessories_ADDKeyboard_ButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Accessories_ADDKeyboard_ButtonActionPerformed
        addToCart("Keyboard", jTextField8);
    }//GEN-LAST:event_Accessories_ADDKeyboard_ButtonActionPerformed

    private void jTextField9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField9ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField9ActionPerformed

    private void Accessories_ADDMouse_ButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Accessories_ADDMouse_ButtonActionPerformed
        addToCart("Mouse", jTextField9);
    }//GEN-LAST:event_Accessories_ADDMouse_ButtonActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
  openOrderHistory();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        openCart();
    }//GEN-LAST:event_jButton2ActionPerformed
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }//<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new BrowseFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AccessoriesButton;
    private javax.swing.JLabel AccessoriesSectionHeaderLabel;
    private javax.swing.JPanel AccessoriesSectionPanel;
    private javax.swing.JButton Accessories_ADDHeadset_Button;
    private javax.swing.JButton Accessories_ADDKeyboard_Button;
    private javax.swing.JButton Accessories_ADDMouse_Button;
    private javax.swing.JButton ComputerPartsButton;
    private javax.swing.JLabel ComputerPartsSectionHeaderLabel;
    private javax.swing.JPanel ComputerPartsSectionPanel;
    private javax.swing.JButton Computer_ADDBattery_Button;
    private javax.swing.JButton Computer_ADDGPU_Button;
    private javax.swing.JButton Computer_ADDRAM_Button;
    private javax.swing.JPanel NetWorkingSectionPanel;
    private javax.swing.JButton NetworkingADD_LANcableButton;
    private javax.swing.JButton NetworkingButton;
    private javax.swing.JLabel NetworkingSectionHeaderLabel;
    private javax.swing.JButton Networking_ADDRouter_Button;
    private javax.swing.JButton Networking_ADDSwitch_Button;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JTextField jTextField9;
    // End of variables declaration//GEN-END:variables
}
