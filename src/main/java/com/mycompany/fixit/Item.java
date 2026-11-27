package com.mycompany.fixit;

public class Item {
    private final String name;
    private final String category;
    private final double price;
    private int quantity;
    private final String imagePath;

    public Item(String name, String category, double price, int quantity, String imagePath) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.imagePath = imagePath;
    }

    public String getName()      { return name; }
    public String getCategory()  { return category; }
    public double getPrice()     { return price; }
    public String getImagePath() { return imagePath; }

    public synchronized int getQuantity() { return quantity; }

    public synchronized boolean isInStock() { return quantity > 0; }

    public synchronized boolean reduce(int n) {
        if (n <= 0 || n > quantity) return false;
        quantity -= n;
        return true;
    }

    public synchronized void increase(int n) {
        if (n > 0) quantity += n;
    }

    public synchronized String toProtocol() {
        return category + "|" + name + "|" + price + "|" + quantity + "|" + imagePath;
    }

    public static Item fromProtocol(String s) {
        String[] p = s.split("\\|");
        return new Item(p[1], p[0], Double.parseDouble(p[2]), Integer.parseInt(p[3]), p[4]);
    }

    @Override
    public String toString() {
        return name + " (" + category + ") - " + price + " SAR - qty " + getQuantity();
    }
}
