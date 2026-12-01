package com.mycompany.fixit;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Shared product-image loader for both the current and legacy storefronts.
 * It supports Maven resources, IDE source folders, and direct project launches.
 */
public final class ProductImages {
    private static final String RESOURCE_DIR = "com/mycompany/fixit/images/";

    private ProductImages() { }

    public static BufferedImage load(String imagePath) {
        String safeName = safeFileName(imagePath);
        if (safeName == null) return null;

        URL resource = ProductImages.class.getResource("/" + RESOURCE_DIR + safeName);
        if (resource != null) {
            try {
                BufferedImage image = ImageIO.read(resource);
                if (image != null) return image;
            } catch (IOException ignored) { }
        }

        for (File candidate : candidates(safeName)) {
            if (!candidate.isFile()) continue;
            try {
                BufferedImage image = ImageIO.read(candidate);
                if (image != null) return image;
            } catch (IOException ignored) { }
        }
        return null;
    }

    public static ImageIcon fallbackIcon(String imagePath, int size) {
        BufferedImage canvas = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(239, 243, 246));
        g.fillRoundRect(2, 2, size - 4, size - 4, 16, 16);
        g.setColor(new Color(36, 52, 71));
        g.setStroke(new BasicStroke(Math.max(2f, size / 28f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = size / 2;
        int cy = size / 2;
        String name = imagePath == null ? "" : imagePath.toLowerCase(java.util.Locale.ROOT);
        if (name.contains("battery")) {
            g.drawRoundRect(cx - 20, cy - 27, 40, 54, 7, 7);
            g.drawRect(cx - 8, cy - 32, 16, 5);
            g.drawLine(cx - 10, cy, cx + 10, cy);
        } else if (name.contains("cable") || name.contains("adapter")) {
            g.drawRoundRect(cx - 23, cy - 13, 46, 26, 5, 5);
            g.drawLine(cx - 23, cy, cx - 34, cy);
            g.drawLine(cx + 23, cy, cx + 34, cy);
            g.drawLine(cx - 10, cy - 5, cx - 10, cy + 5);
            g.drawLine(cx, cy - 5, cx, cy + 5);
            g.drawLine(cx + 10, cy - 5, cx + 10, cy + 5);
        } else if (name.contains("ram")) {
            g.drawRoundRect(cx - 31, cy - 11, 62, 22, 4, 4);
            for (int i = -20; i <= 20; i += 10) g.drawRect(cx + i, cy - 6, 6, 10);
            g.drawLine(cx - 24, cy + 13, cx - 24, cy + 20);
            g.drawLine(cx + 24, cy + 13, cx + 24, cy + 20);
        } else if (name.contains("ssd")) {
            g.drawRoundRect(cx - 28, cy - 18, 56, 36, 7, 7);
            g.drawOval(cx + 17, cy + 7, 5, 5);
        } else if (name.contains("router")) {
            g.drawRoundRect(cx - 28, cy - 7, 56, 28, 5, 5);
            g.drawLine(cx - 17, cy - 7, cx - 23, cy - 27);
            g.drawLine(cx + 17, cy - 7, cx + 23, cy - 27);
            for (int i = -12; i <= 12; i += 12) g.fillOval(cx + i - 2, cy + 3, 4, 4);
        } else if (name.contains("keyboard")) {
            g.drawRoundRect(cx - 31, cy - 17, 62, 34, 5, 5);
            for (int y = -9; y <= 7; y += 8)
                for (int x = -22; x <= 22; x += 11) g.drawRoundRect(cx + x, cy + y, 7, 5, 2, 2);
        } else if (name.contains("mouse")) {
            g.drawRoundRect(cx - 17, cy - 29, 34, 58, 16, 16);
            g.drawLine(cx, cy - 26, cx, cy - 8);
        } else if (name.contains("charger")) {
            g.drawRoundRect(cx - 18, cy - 22, 36, 44, 6, 6);
            g.drawLine(cx - 8, cy - 22, cx - 8, cy - 31);
            g.drawLine(cx + 8, cy - 22, cx + 8, cy - 31);
            g.drawLine(cx, cy + 22, cx, cy + 31);
        } else {
            g.drawRoundRect(cx - 23, cy - 23, 46, 46, 8, 8);
            g.drawLine(cx - 13, cy, cx + 13, cy);
            g.drawLine(cx, cy - 13, cx, cy + 13);
        }
        g.dispose();
        return new ImageIcon(canvas);
    }

    private static String safeFileName(String imagePath) {
        if (imagePath == null) return null;
        String name = imagePath.replace('\\\\', '/').trim();
        int slash = name.lastIndexOf('/');
        if (slash >= 0) name = name.substring(slash + 1);
        if (name.isEmpty() || name.equals(".") || name.equals("..") || name.contains("..")) return null;
        return name;
    }

    private static java.util.List<File> candidates(String name) {
        java.util.List<File> result = new java.util.ArrayList<>();
        Path current = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        for (int depth = 0; current != null && depth < 6; depth++, current = current.getParent()) {
            add(result, current.resolve("src/main/resources/" + RESOURCE_DIR + name));
            add(result, current.resolve("src/" + RESOURCE_DIR + name));
            add(result, current.resolve("images/" + name));
            add(result, current.resolve("FixIT/src/main/resources/" + RESOURCE_DIR + name));
        }
        try {
            URL location = ProductImages.class.getProtectionDomain().getCodeSource().getLocation();
            if (location != null && "file".equalsIgnoreCase(location.getProtocol())) {
                Path classes = Paths.get(location.toURI()).toAbsolutePath().normalize();
                Path root = classes;
                for (int i = 0; i < 3 && root.getParent() != null; i++) root = root.getParent();
                add(result, root.resolve("src/main/resources/" + RESOURCE_DIR + name));
            }
        } catch (Exception ignored) { }
        return result;
    }

    private static void add(java.util.List<File> files, Path path) {
        File candidate = path.toFile();
        if (!files.contains(candidate)) files.add(candidate);
    }
}
