package com.mycompany.fixit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Premium repair-guides window with one-click kits linked to the live cart. */
public final class RepairGuidesFrame extends JFrame {
    private static final Color NAVY = new Color(29, 43, 59);
    private static final Color GOLD = new Color(245, 174, 55);
    private static final Color CANVAS = new Color(246, 247, 249);
    private static final Color MUTED = new Color(112, 125, 139);

    private final List<Item> inventory;
    private final Cart cart;

    public RepairGuidesFrame(List<Item> inventory, Cart cart) {
        super("FixIT | Repair Guides");
        this.inventory = List.copyOf(inventory);
        this.cart = cart;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(850, 650));
        setSize(980, 760);
        setLocationRelativeTo(null);
        build();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(CANVAS);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("FIXIT WORKBENCH  /  LEARN & PREPARE");
        eyebrow.setForeground(new Color(170, 119, 32));
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 10));
        JLabel title = new JLabel("Repair guides");
        title.setForeground(NAVY);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        JLabel subtitle = new JLabel("Practical checklists, safety notes, and toolkits matched to the store.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        heading.add(eyebrow);
        heading.add(Box.createVerticalStrut(7));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);
        root.add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(0, 1, 0, 14));
        cards.setOpaque(false);
        for (RepairGuide guide : RepairGuideCatalog.getAll()) cards.add(createCard(guide));
        JScrollPane scroll = new JScrollPane(cards);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CANVAS);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel createCard(RepairGuide guide) {
        JPanel card = new JPanel(new BorderLayout(16, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 231, 236)),
                new EmptyBorder(18, 20, 18, 20)));

        JPanel top = new JPanel(new BorderLayout(10, 4));
        top.setOpaque(false);
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(guide.getTitle());
        name.setForeground(NAVY);
        name.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel meta = new JLabel(guide.getLevel() + "   •   " + guide.getDuration());
        meta.setForeground(new Color(170, 119, 32));
        meta.setFont(new Font("SansSerif", Font.BOLD, 11));
        titleBlock.add(name);
        titleBlock.add(Box.createVerticalStrut(5));
        titleBlock.add(meta);
        top.add(titleBlock, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JLabel summary = new JLabel("<html><div style='width:700px'>" + escape(guide.getSummary()) + "</div></html>");
        summary.setForeground(new Color(62, 75, 88));
        summary.setFont(new Font("SansSerif", Font.PLAIN, 12));
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(summary);
        body.add(Box.createVerticalStrut(10));

        JTextArea steps = new JTextArea();
        StringBuilder text = new StringBuilder();
        int n = 1;
        for (String step : guide.getSteps()) text.append(n++).append(". ").append(step).append("\n");
        steps.setText(text.toString().trim());
        steps.setEditable(false);
        steps.setLineWrap(true);
        steps.setWrapStyleWord(true);
        steps.setOpaque(false);
        steps.setForeground(new Color(62, 75, 88));
        steps.setFont(new Font("SansSerif", Font.PLAIN, 12));
        steps.setBorder(new EmptyBorder(0, 0, 0, 0));
        steps.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(steps);
        body.add(Box.createVerticalStrut(9));

        JLabel safety = new JLabel("<html><div style='width:700px'><b>Safety:</b> " + escape(guide.getSafetyNote()) + "</div></html>");
        safety.setForeground(new Color(150, 83, 35));
        safety.setFont(new Font("SansSerif", Font.PLAIN, 11));
        safety.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(safety);
        card.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton kit = new JButton("Add recommended kit to cart");
        kit.setBackground(NAVY);
        kit.setForeground(Color.WHITE);
        kit.setFocusPainted(false);
        kit.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY),
                new EmptyBorder(9, 15, 9, 15)));
        kit.setFont(new Font("SansSerif", Font.BOLD, 11));
        kit.addActionListener(e -> addKit(guide));
        footer.add(kit);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void addKit(RepairGuide guide) {
        int added = 0;
        StringBuilder missing = new StringBuilder();
        for (String requiredName : guide.getKitItems()) {
            Item match = inventory.stream()
                    .filter(item -> item.getName().equalsIgnoreCase(requiredName))
                    .findFirst().orElse(null);
            if (match == null) {
                if (missing.length() > 0) missing.append(", ");
                missing.append(requiredName);
            } else {
                added += cart.addItem(match, 1);
            }
        }
        String message = added > 0 ? added + " item(s) added to your cart." : "No items could be added (check stock).";
        if (missing.length() > 0) message += "\nUnavailable catalog items: " + missing;
        JOptionPane.showMessageDialog(this, message, "Recommended kit", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
