package com.mycompany.fixit;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PartPassportStoreTest {
    @TempDir Path temp;

    @Test
    void createsBatchAndUniqueUnpredictablePassportThatSurvivesRestart() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch first = store.createBatch("BAT-001", "Laptop Battery", "Supplier A",
                PartBatch.SourceType.AFTERMARKET, PartBatch.QualityTier.PREMIUM,
                "invoice-ref-001", 90, "demo-tech");
        PartBatch second = store.createBatch("BAT-002", "Laptop Battery", "Supplier B",
                PartBatch.SourceType.UNKNOWN, PartBatch.QualityTier.UNRATED, "", 0, "demo-tech");

        String code1 = store.passportForBatch(first.batchId()).orElseThrow().publicCode();
        String code2 = store.passportForBatch(second.batchId()).orElseThrow().publicCode();
        assertNotEquals(code1, code2);
        assertTrue(code1.length() >= 24);

        PartPassportStore reloaded = new PartPassportStore(temp);
        assertEquals("BAT-001", reloaded.publicPassport(code1).orElseThrow().batch().batchCode());
        assertTrue(reloaded.publicPassport(code2).isPresent());
    }

    @Test
    void refusesOemLabelWithoutSourceEvidence() {
        PartPassportStore store = new PartPassportStore(temp);
        assertThrows(IllegalArgumentException.class, () -> store.createBatch("BAT-OEM", "Battery", "",
                PartBatch.SourceType.OEM, PartBatch.QualityTier.PREMIUM, "", 30, "tester"));
    }

    @Test
    void recordsHonestTestStatusAndPersistsIt() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch batch = store.createBatch("BAT-TEST", "Screen", "", PartBatch.SourceType.UNKNOWN,
                PartBatch.QualityTier.UNRATED, "", 30, "tester");
        store.addTest(PartTest.create(batch.batchId(), "Display inspection", "No dead pixels",
                "", "", PartTest.Status.NOT_TESTED, "tester", "No measurement supplied"), "tester");

        PartPassportStore reloaded = new PartPassportStore(temp);
        PartPassportStore.PublicPassport passport = reloaded.publicPassport(
                reloaded.passportForBatch(batch.batchId()).orElseThrow().publicCode()).orElseThrow();
        assertEquals(PartTest.Status.NOT_TESTED, passport.tests().get(0).status());
        assertEquals("", passport.tests().get(0).measuredValue());
    }

    @Test
    void failedBatchCannotBeInstalled() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch batch = store.createBatch("BAT-FAIL", "Laptop Battery", "", PartBatch.SourceType.AFTERMARKET,
                PartBatch.QualityTier.STANDARD, "", 30, "tester");
        store.addTest(PartTest.create(batch.batchId(), "Voltage check", "Within rated range",
                "Out of range", "V", PartTest.Status.FAIL, "tester", ""), "tester");

        assertThrows(IllegalArgumentException.class, () ->
                store.linkRepair("TK-123", batch.batchId(), "demo-tech",
                        PartTest.Status.PASS, "", "demo-tech"));
    }

    @Test
    void linksRepairToActualBatchAndCalculatesWarranty() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch batch = store.createBatch("BAT-REPAIR", "Laptop Battery", "", PartBatch.SourceType.OEM,
                PartBatch.QualityTier.PREMIUM, "supplier-invoice-9", 60, "demo-tech");
        store.addTest(PartTest.create(batch.batchId(), "Voltage check", "Within rated range",
                "11.9", "V", PartTest.Status.PASS, "demo-tech", ""), "demo-tech");
        PartRepairRecord record = store.linkRepair("TK-123", batch.batchId(), "demo-tech",
                PartTest.Status.PASS, "Post-installation check completed", "demo-tech");
        assertEquals("TK-123", record.ticketId());
        assertEquals(batch.batchId(), record.batchId());
        assertEquals(60, java.time.Duration.between(record.installedAt(), record.warrantyEnd()).toDays());
    }

    @Test
    void installationRequiresAtLeastOnePassedTest() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch batch = store.createBatch("BAT-NOTEST", "USB-C Port", "", PartBatch.SourceType.AFTERMARKET,
                PartBatch.QualityTier.STANDARD, "", 30, "tester");
        assertThrows(IllegalArgumentException.class, () ->
                store.linkRepair("TK-456", batch.batchId(), "demo-tech",
                        PartTest.Status.NOT_TESTED, "", "demo-tech"));
    }

    @Test
    void batchCanBeQuarantinedAndCannotBeInstalled() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch batch = store.createBatch("BAT-BLOCK", "Screen", "", PartBatch.SourceType.AFTERMARKET,
                PartBatch.QualityTier.STANDARD, "", 30, "tester");
        store.addTest(PartTest.create(batch.batchId(), "Visual check", "No defects", "", "",
                PartTest.Status.PASS, "tester", ""), "tester");
        store.blockBatch(batch.batchId(), "Supplier recall", "tester");
        assertTrue(store.batch(batch.batchId()).orElseThrow().blocked());
        assertThrows(IllegalArgumentException.class, () ->
                store.linkRepair("TK-789", batch.batchId(), "demo-tech",
                        PartTest.Status.PASS, "", "demo-tech"));
    }

    @Test
    void duplicateTestTypeIsRejected() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch batch = store.createBatch("BAT-DUP", "Battery", "", PartBatch.SourceType.AFTERMARKET,
                PartBatch.QualityTier.STANDARD, "", 30, "tester");
        store.addTest(PartTest.create(batch.batchId(), "Voltage check", "10-12V", "11V", "V",
                PartTest.Status.PASS, "tester", ""), "tester");
        assertThrows(IllegalArgumentException.class, () -> store.addTest(
                PartTest.create(batch.batchId(), "voltage CHECK", "10-12V", "11V", "V",
                        PartTest.Status.PASS, "tester", ""), "tester"));
    }

    @Test
    void repairHistoryIsFilteredByOwnedTicketIds() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch batch = store.createBatch("BAT-HISTORY", "Laptop Battery", "", PartBatch.SourceType.AFTERMARKET,
                PartBatch.QualityTier.PREMIUM, "", 90, "tester");
        store.addTest(PartTest.create(batch.batchId(), "Capacity check", "At least 80%", "90", "%",
                PartTest.Status.PASS, "tester", ""), "tester");
        store.linkRepair("OWNED-TICKET", batch.batchId(), "demo-tech", PartTest.Status.PASS, "", "demo-tech");
        assertEquals(1, store.repairsForTickets(java.util.Set.of("OWNED-TICKET")).size());
        assertTrue(store.repairsForTickets(java.util.Set.of("OTHER-TICKET")).isEmpty());
    }


    @Test
    void duplicateBatchLinkForSameRepairTicketIsRejected() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch batch = store.createBatch("BAT-LINK-DUP", "Laptop Battery", "",
                PartBatch.SourceType.AFTERMARKET, PartBatch.QualityTier.STANDARD, "", 30, "tester");
        store.addTest(PartTest.create(batch.batchId(), "Capacity check", "At least 80%", "95", "%",
                PartTest.Status.PASS, "tester", ""), "tester");
        store.linkRepair("TK-DUP", batch.batchId(), "demo-tech", PartTest.Status.PASS, "", "demo-tech");
        assertThrows(IllegalArgumentException.class, () ->
                store.linkRepair("TK-DUP", batch.batchId(), "demo-tech", PartTest.Status.PASS, "", "demo-tech"));
    }


    @Test
    void testHistoryCanBeRetrievedForSelectedBatch() {
        PartPassportStore store = new PartPassportStore(temp);
        PartBatch batch = store.createBatch("BAT-VIEW", "Laptop Screen", "",
                PartBatch.SourceType.AFTERMARKET, PartBatch.QualityTier.STANDARD, "", 30, "tester");
        store.addTest(PartTest.create(batch.batchId(), "Visual inspection", "No visible damage", "",
                "", PartTest.Status.NOT_TESTED, "tester", ""), "tester");
        assertEquals(1, store.testsFor(batch.batchId()).size());
        assertEquals(PartTest.Status.NOT_TESTED, store.testsFor(batch.batchId()).get(0).status());
    }

}