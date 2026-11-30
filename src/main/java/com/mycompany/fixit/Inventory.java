package com.mycompany.fixit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Inventory {
    public static final String CAT_PARTS = "Computer Parts";
    public static final String CAT_NET   = "Networking";
    public static final String CAT_ACC   = "Accessories";
    public static final String CAT_REPAIR = "Repair Tools";

    private final Map<String, List<Item>> categories = new LinkedHashMap<>();

    public Inventory() {
        categories.put(CAT_PARTS, new ArrayList<>());
        categories.put(CAT_NET, new ArrayList<>());
        categories.put(CAT_ACC, new ArrayList<>());
        categories.put(CAT_REPAIR, new ArrayList<>());

        add(new Item("RAM 16GB",        CAT_PARTS, 150, 10, "ram.png"));
        add(new Item("SSD 512GB",       CAT_PARTS, 300, 5,  "ssd.png"));
        add(new Item("Laptop Battery",  CAT_PARTS, 220, 8,  "battery.png"));

        add(new Item("Router",           CAT_NET, 200, 8,  "router.png"));
        add(new Item("Network Adapter",  CAT_NET, 80,  12, "adapter.png"));
        add(new Item("Ethernet Cable",   CAT_NET, 25,  20, "cable.png"));

        add(new Item("Charger",   CAT_ACC, 90, 15, "charger.png"));
        add(new Item("Keyboard",  CAT_ACC, 120, 10, "keyboard.png"));
        add(new Item("Mouse",     CAT_ACC, 60, 14, "mouse.png"));

        // Repair and maintenance tools
        add(new Item("Precision Screwdriver Kit", CAT_REPAIR, 85, 12, "screwdriver-kit.png"));
        add(new Item("Anti-Static Wrist Strap", CAT_REPAIR, 35, 20, "wrist-strap.png"));
        add(new Item("ESD Repair Mat", CAT_REPAIR, 95, 8, "esd-mat.png"));
        add(new Item("Spudger Opening Tool Set", CAT_REPAIR, 45, 15, "spudger-set.png"));
        add(new Item("Magnetic Parts Tray", CAT_REPAIR, 25, 18, "parts-tray.png"));
        add(new Item("Digital Multimeter", CAT_REPAIR, 110, 10, "multimeter.png"));
        add(new Item("RJ45 Crimping Tool", CAT_REPAIR, 75, 9, "crimping-tool.png"));
        add(new Item("Network Cable Tester", CAT_REPAIR, 130, 7, "cable-tester.png"));
        add(new Item("Thermal Paste", CAT_REPAIR, 30, 25, "thermal-paste.png"));
        add(new Item("Compressed Air Duster", CAT_REPAIR, 40, 12, "air-duster.png"));
    }

    private void add(Item item) {
        categories.get(item.getCategory()).add(item);
    }

    public synchronized List<String> getCategoryNames() {
        return new ArrayList<>(categories.keySet());
    }

    public synchronized List<Item> getItems(String category) {
        List<Item> l = categories.get(category);
        return l == null ? new ArrayList<>() : new ArrayList<>(l);
    }

    public synchronized List<Item> getAllItems() {
        List<Item> all = new ArrayList<>();
        for (List<Item> l : categories.values()) all.addAll(l);
        return all;
    }

    public synchronized Item findItem(String name) {
        for (Item i : getAllItems())
            if (i.getName().equals(name)) return i;
        return null;
    }
    public synchronized boolean reduceStock(String name, int qty) {
        Item item = findItem(name);
        return item != null && item.reduce(qty);
    }

    public synchronized void restoreStock(String name, int qty) {
        Item item = findItem(name);
        if (item != null) item.increase(qty);
    }

    public synchronized String toProtocolString() {
        StringBuilder sb = new StringBuilder("STOCK:");
        for (Item i : getAllItems()) sb.append(i.toProtocol()).append(";");
        return sb.toString();
    }

    public static List<Item> parseProtocolString(String line) {
        List<Item> result = new ArrayList<>();
        if (!line.startsWith("STOCK:")) return result;
        String body = line.substring("STOCK:".length());
        for (String part : body.split(";")) {
            if (!part.trim().isEmpty()) result.add(Item.fromProtocol(part));
        }
        return result;
    }
}