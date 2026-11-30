package com.mycompany.fixit;

import java.time.Instant;
import java.util.UUID;

/** A factual test event. Missing measurements remain empty rather than fabricated. */
public record PartTest(String testId, String batchId, String testType, String expectedCriteria,
                       String measuredValue, String unit, Status status, String testedBy,
                       Instant testedAt, String notes) {
    public enum Status { PASS, FAIL, NOT_TESTED }
    public PartTest {
        testId = clean(testId, 64, "test id");
        batchId = clean(batchId, 64, "batch id");
        testType = clean(testType, 100, "test type");
        expectedCriteria = optional(expectedCriteria, 200);
        measuredValue = optional(measuredValue, 100);
        unit = optional(unit, 30);
        status = status == null ? Status.NOT_TESTED : status;
        testedBy = optional(testedBy, 40);
        testedAt = testedAt == null ? Instant.now() : testedAt;
        notes = optional(notes, 500);
    }
    public static PartTest create(String batchId, String type, String expected, String measured,
                                  String unit, Status status, String tester, String notes) {
        return new PartTest("PT-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(),
                batchId, type, expected, measured, unit, status, tester, Instant.now(), notes);
    }
    private static String clean(String v, int max, String label) {
        if (v == null || v.isBlank() || v.length() > max || v.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException("Invalid " + label + ".");
        return v.trim();
    }
    private static String optional(String v, int max) {
        String value = v == null ? "" : v.trim();
        if (value.length() > max || value.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException("Invalid field.");
        return value;
    }
}