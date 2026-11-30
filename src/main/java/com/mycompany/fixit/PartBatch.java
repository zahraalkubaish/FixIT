package com.mycompany.fixit;

import java.time.Instant;
import java.util.UUID;

/** A traceable inventory batch; provenance and quality belong to the batch, not the SKU. */
public record PartBatch(
        String batchId, String batchCode, String productName, String supplierName,
        SourceType sourceType, QualityTier qualityTier, String sourceEvidenceReference,
        int warrantyDays, Instant receivedAt, boolean blocked) {

    public enum SourceType { OEM, AUTHORIZED_DISTRIBUTOR, AFTERMARKET, UNKNOWN }
    public enum QualityTier { PREMIUM, STANDARD, BASIC, UNRATED }

    public PartBatch {
        batchId = required(batchId, "batch id", 64);
        batchCode = required(batchCode, "batch code", 64);
        productName = required(productName, "product name", 120);
        supplierName = optional(supplierName, 120);
        sourceType = sourceType == null ? SourceType.UNKNOWN : sourceType;
        qualityTier = qualityTier == null ? QualityTier.UNRATED : qualityTier;
        sourceEvidenceReference = optional(sourceEvidenceReference, 300);
        if (warrantyDays < 0 || warrantyDays > 3650) throw new IllegalArgumentException("Invalid warranty duration.");
        receivedAt = receivedAt == null ? Instant.now() : receivedAt;
    }

    public static PartBatch create(String code, String product, String supplier, SourceType source,
                                   QualityTier quality, String evidence, int warrantyDays) {
        return new PartBatch("PB-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(),
                code, product, supplier, source, quality, evidence, warrantyDays, Instant.now(), false);
    }

    public PartBatch withBlocked(boolean value) {
        return new PartBatch(batchId, batchCode, productName, supplierName, sourceType, qualityTier,
                sourceEvidenceReference, warrantyDays, receivedAt, value);
    }

    private static String required(String v, String label, int max) {
        if (v == null || v.isBlank() || v.length() > max || v.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException("Invalid " + label + ".");
        return v.trim();
    }
    private static String optional(String v, int max) {
        String value = v == null ? "" : v.trim();
        if (value.length() > max || value.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException("Invalid optional field.");
        return value;
    }
}