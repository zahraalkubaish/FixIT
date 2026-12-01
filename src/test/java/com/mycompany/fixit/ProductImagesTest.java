package com.mycompany.fixit;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class ProductImagesTest {
    @Test
    void bundledProductImagesAreReadable() {
        String[] bundled = {
            "adapter.png", "battery.png", "cable.png", "charger.png",
            "keyboard.png", "mouse.png", "ram.png", "router.png", "ssd.png"
        };
        for (String name : bundled) {
            BufferedImage image = ProductImages.load(name);
            assertNotNull(image, "Expected bundled product image to load: " + name);
            assertTrue(image.getWidth() > 0 && image.getHeight() > 0,
                    "Expected valid image dimensions: " + name);
        }
    }

    @Test
    void missingImagesCanUseVisibleFallbackArtwork() {
        assertNull(ProductImages.load("this-image-does-not-exist.png"));
        assertNotNull(ProductImages.fallbackIcon("screwdriver-kit.png", 80));
    }

    @Test
    void rejectsUnsafeImagePaths() {
        assertNull(ProductImages.load("../outside.png"));
        assertNull(ProductImages.load(null));
    }
}
