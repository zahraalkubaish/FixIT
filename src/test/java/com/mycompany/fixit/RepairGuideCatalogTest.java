package com.mycompany.fixit;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class RepairGuideCatalogTest {
    @Test
    void everyGuideHasStepsSafetyNotesAndAUsableKit() {
        List<Item> stock = new Inventory().getAllItems();
        assertFalse(RepairGuideCatalog.getAll().isEmpty());

        for (RepairGuide guide : RepairGuideCatalog.getAll()) {
            assertFalse(guide.getSteps().isEmpty(), guide.getTitle());
            assertFalse(guide.getSafetyNote().isBlank(), guide.getTitle());
            assertFalse(guide.getKitItems().isEmpty(), guide.getTitle());

            for (String required : guide.getKitItems()) {
                assertTrue(stock.stream().anyMatch(item -> item.getName().equalsIgnoreCase(required)),
                        () -> guide.getTitle() + " references missing catalog item: " + required);
            }
        }
    }
}
