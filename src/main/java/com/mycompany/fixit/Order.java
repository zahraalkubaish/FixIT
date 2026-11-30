package com.mycompany.fixit;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Locale;

/**
 * Model for a single order, used on BOTH the client and server side.
 * The server keeps a List<Order> per user; the client uses the same class to
 * display the order history and to know which orderId to cancel.
 *
 * Wire format (single line, separated by ';' between orders when sent in a batch):
 *   orderId|username|timestampMillis|status|itemName,qty,unitPrice;itemName,qty,unitPrice
 *
 * Example:
 *   dmw-1697798400123|dmw|1697798400123|CONFIRMED|Router,2,200.0;Mouse,1,60.0
 */

public class Order {

    public static class Line {
        private final String name;
        private final int qty;
        private final double unitPrice;

        public Line(String name, int qty, double unitPrice) {
            this.name = name;
            this.qty = qty;
            this.unitPrice = unitPrice;
        }
        public String getName()      { return name; }
        public int    getQty()       { return qty; }
        public double getUnitPrice() { return unitPrice; }
        public double getSubtotal()  { return qty * unitPrice; }

        public String toProtocol() {
            return name + "," + qty + "," + unitPrice;
        }
        public static Line fromProtocol(String s) {
            String[] p = s.split(",");
            return new Line(p[0], Integer.parseInt(p[1]), Double.parseDouble(p[2]));
        }
    }

    private final String orderId;
    private final String username;
    private final long timestampMillis;
    private final List<Line> lines;
    private volatile String status;   // "CONFIRMED" or "CANCELLED"

    public Order(String orderId, String username, long timestampMillis, List<Line> lines, String status) {
        this.orderId = orderId;
        this.username = username;
        this.timestampMillis = timestampMillis;
        this.lines = List.copyOf(lines);
        this.status = status;
    }

    // Convenience constructor used by the server when an ORDER: message arrives.
    public Order(String username, List<Line> lines) {
        this.username = username;
        this.lines = List.copyOf(lines);
        this.timestampMillis = System.currentTimeMillis();
        this.orderId = username + "-" + UUID.randomUUID();
        this.status = "CONFIRMED";
    }

    public String getOrderId()        { return orderId; }
    public String getUsername()       { return username; }
    public long   getTimestampMillis(){ return timestampMillis; }
    public List<Line> getLines()      { return lines; }
    public String getStatus()         { return status; }
    public void   setStatus(String s) { this.status = s; }

    public double getTotal() {
        double t = 0;
        for (Line l : lines) t += l.getSubtotal();
        return t;
    }

    /** Human-readable timestamp for the Order History window. */
    public String getFormattedTimestamp() {
        return LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(timestampMillis),
                java.time.ZoneId.systemDefault()
        ).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /** One-liner used in the Order History list. */
    public String toDisplayString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(status).append("] ")
          .append(getFormattedTimestamp())
          .append("  total=").append(String.format(Locale.ROOT, "%.2f", getTotal())).append(" SAR")
          .append("  (").append(orderId).append(")");
        return sb.toString();
    }

    public String toProtocol() {
        StringBuilder sb = new StringBuilder();
        sb.append(orderId).append("|")
          .append(username).append("|")
          .append(timestampMillis).append("|")
          .append(status);
        for (Line l : lines) sb.append("|").append(l.toProtocol());
        return sb.toString();
    }

    public static Order fromProtocol(String s) {
        String[] p = s.split("\\|");
        String orderId = p[0];
        String username = p[1];
        long ts = Long.parseLong(p[2]);
        String status = p[3];
        List<Line> lines = new ArrayList<>();
        for (int i = 4; i < p.length; i++) {
            if (!p[i].isEmpty()) lines.add(Line.fromProtocol(p[i]));
        }
        return new Order(orderId, username, ts, lines, status);
    }
}