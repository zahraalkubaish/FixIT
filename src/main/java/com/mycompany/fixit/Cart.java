package com.mycompany.fixit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Client-side shopping cart (model). Lines are keyed by item name.
 * Thread-safe: the socket listener thread and the Swing thread both use it.
 * Views subscribe with addListener() and are told whenever the cart changes.
 */
public class Cart {

    /** One row of the cart. */
    public static class Line {
        private final String name;
        private final double price;
        private int quantity;
        private int stock;       // latest known stock for this item

        private Line(String name, double price, int quantity, int stock) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
            this.stock = stock;
        }

        public String getName()     { return name; }
        public double getPrice()    { return price; }
        public int getQuantity()    { return quantity; }
        public double getSubtotal() { return price * quantity; }
    }

    /** Publish-subscribe: notified after every change. note may be null. */
    public interface CartListener {
        void cartChanged(String note);
    }

    private final Map<String, Line> lines = new LinkedHashMap<>();
    private final List<CartListener> listeners = new ArrayList<>();

    public void addListener(CartListener l) {
        synchronized (listeners) {
            if (!listeners.contains(l)) listeners.add(l);
        }
    }

    public void removeListener(CartListener l) {
        synchronized (listeners) { listeners.remove(l); }
    }

    private void fire(String note) {
        List<CartListener> copy;
        synchronized (listeners) { copy = new ArrayList<>(listeners); }
        for (CartListener l : copy) l.cartChanged(note);
    }

    /**
     * Called by the browse screen's Add button.
     * Merges with an existing line and never exceeds the stock.
     * @return how many units were actually added (0 if none)
     */
    public int addItem(Item item, int qty) {
        if (qty <= 0) return 0;
        int added;
        synchronized (this) {
            int stock = item.getQuantity();
            Line line = lines.get(item.getName());
            int current = (line == null) ? 0 : line.quantity;
            int newQty = Math.min(current + qty, stock);
            added = newQty - current;
            if (added <= 0) return 0;
            if (line == null) {
                lines.put(item.getName(),
                        new Line(item.getName(), item.getPrice(), newQty, stock));
            } else {
                line.quantity = newQty;
                line.stock = stock;
            }
        }
        fire(null);
        return added;
    }

    /** Updates one line quantity without exceeding the latest known stock. */
    public boolean updateQuantity(String name, int requestedQuantity) {
        boolean changed = false;
        synchronized (this) {
            Line line = lines.get(name);
            if (line == null) return false;
            int next = Math.max(1, Math.min(requestedQuantity, line.stock));
            changed = next != line.quantity;
            line.quantity = next;
        }
        if (changed) fire(null);
        return changed;
    }

    /** Removes a whole line from the cart. */
    public void removeItem(String name) {
        boolean removed;
        synchronized (this) { removed = lines.remove(name) != null; }
        if (removed) fire(null);
    }

    /**
     * Called when the server announces a new stock level for an item
     * (e.g. after another user's order). Lowers the cart quantity if it
     * is above the new stock; removes the line if the stock is 0.
     */
    public void onStockChanged(String name, int newStock) {
        String note = null;
        synchronized (this) {
            Line line = lines.get(name);
            if (line == null) return;
            line.stock = newStock;
            if (newStock <= 0) {
                lines.remove(name);
                note = name + " is out of stock and was removed from your cart.";
            } else if (line.quantity > newStock) {
                line.quantity = newStock;
                note = "Quantity of " + name + " updated to " + newStock + ".";
            } else {
                return; // cart still valid, nothing to refresh
            }
        }
        fire(note);
    }

    /**
     * Called when the client receives a full "STOCK:..." line from the server.
     * Pass the result of Inventory.parseProtocolString(line).
     * Updates every cart line at once and notifies the views a single time.
     */
    public void onStockUpdate(List<Item> items) {
        List<String> notes = new ArrayList<>();
        boolean changed = false;
        synchronized (this) {
            for (Item item : items) {
                Line line = lines.get(item.getName());
                if (line == null) continue;
                int newStock = item.getQuantity();
                line.stock = newStock;
                if (newStock <= 0) {
                    lines.remove(item.getName());
                    notes.add(item.getName() + " is out of stock and was removed from your cart.");
                    changed = true;
                } else if (line.quantity > newStock) {
                    line.quantity = newStock;
                    notes.add("Quantity of " + item.getName() + " updated to " + newStock + ".");
                    changed = true;
                }
            }
        }
        if (changed) fire(String.join(" ", notes));
    }

    /** Snapshot of the lines for display. */
    public synchronized List<Line> getLines() {
        return new ArrayList<>(lines.values());
    }

    public synchronized double getTotal() {
        double total = 0;
        for (Line l : lines.values()) total += l.getSubtotal();
        return total;
    }

    public synchronized boolean isEmpty() { return lines.isEmpty(); }

    /** Phase 2: call after the server confirms the order. */
    public void clear() {
        synchronized (this) { lines.clear(); }
        fire(null);
    }

    /**
     * Phase 2 helper: one line per item, "name|quantity".
     * Adjust to match your teammates' protocol.
     */
    public synchronized String toProtocol() {
        StringBuilder sb = new StringBuilder();
        for (Line l : lines.values()) {
            if (sb.length() > 0) sb.append(";");
            sb.append(l.name).append("|").append(l.quantity);
        }
        return sb.toString();
    }
}
