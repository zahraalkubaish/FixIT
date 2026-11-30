package com.mycompany.fixit;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

/** Public read-only token linking to a batch passport. */
public record PartPassport(String batchId, String publicCode, Instant createdAt, boolean active) {
    private static final SecureRandom RANDOM = new SecureRandom();
    public PartPassport {
        if (batchId == null || batchId.isBlank()) throw new IllegalArgumentException("Batch is required.");
        if (publicCode == null || publicCode.length() < 24) throw new IllegalArgumentException("Invalid public code.");
        createdAt = createdAt == null ? Instant.now() : createdAt;
    }
    public static PartPassport create(String batchId) {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return new PartPassport(batchId, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes), Instant.now(), true);
    }
}