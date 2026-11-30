package com.mycompany.fixit;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/** Repair-to-batch association. Username is a demo identifier, not authenticated identity. */
public record PartRepairRecord(String recordId, String ticketId, String batchId, String technician,
                               Instant installedAt, PartTest.Status postInstallStatus,
                               Instant warrantyEnd, String notes) {
    public PartRepairRecord {
        if (recordId == null || recordId.isBlank()) throw new IllegalArgumentException("Record id required.");
        if (ticketId == null || ticketId.isBlank()) throw new IllegalArgumentException("Repair ticket required.");
        if (batchId == null || batchId.isBlank()) throw new IllegalArgumentException("Batch required.");
        technician = technician == null ? "" : technician.trim();
        installedAt = installedAt == null ? Instant.now() : installedAt;
        postInstallStatus = postInstallStatus == null ? PartTest.Status.NOT_TESTED : postInstallStatus;
        warrantyEnd = warrantyEnd == null ? installedAt : warrantyEnd;
        notes = notes == null ? "" : notes.trim();
    }
    public static PartRepairRecord create(String ticket, PartBatch batch, String technician,
                                          PartTest.Status status, String notes) {
        Instant installed = Instant.now();
        return new PartRepairRecord("PR-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(),
                ticket, batch.batchId(), technician, installed, status,
                installed.plus(batch.warrantyDays(), ChronoUnit.DAYS), notes);
    }
}