package com.mycompany.fixit;

import java.time.Instant;
import java.util.UUID;

/** A customer repair request persisted by the FixIT server. */
public final class RepairTicket {
    public enum Status { OPEN, DIAGNOSING, IN_REPAIR, READY, CLOSED }

    private final String ticketId;
    private final String customerUsername;
    private final String deviceModel;
    private final String issueSummary;
    private final String priority;
    private final Instant createdAt;
    private volatile Status status;

    public RepairTicket(String customerUsername, String deviceModel, String issueSummary, String priority) {
        this("TK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                customerUsername, deviceModel, issueSummary, priority, Status.OPEN, Instant.now());
    }

    public RepairTicket(String ticketId, String customerUsername, String deviceModel,
                        String issueSummary, String priority, Status status, Instant createdAt) {
        this.ticketId = require(ticketId, "ticket id", 64);
        this.customerUsername = require(customerUsername, "customer", 40);
        this.deviceModel = require(deviceModel, "device model", 100);
        this.issueSummary = require(issueSummary, "issue", 500);
        this.priority = normalizePriority(priority);
        this.status = status == null ? Status.OPEN : status;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    private static String require(String value, String label, int max) {
        if (value == null || value.isBlank() || value.length() > max
                || value.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Invalid " + label + ".");
        }
        return value.trim();
    }

    private static String normalizePriority(String value) {
        String p = value == null ? "Standard" : value.trim();
        return switch (p.toLowerCase()) {
            case "low" -> "Low";
            case "high" -> "High";
            default -> "Standard";
        };
    }

    public String getTicketId() { return ticketId; }
    public String getCustomerUsername() { return customerUsername; }
    public String getDeviceModel() { return deviceModel; }
    public String getIssueSummary() { return issueSummary; }
    public String getPriority() { return priority; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setStatus(Status status) { if (status != null) this.status = status; }
}
