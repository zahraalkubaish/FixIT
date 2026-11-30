package com.mycompany.fixit;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Synchronized, TSV-backed store for Part Passport MVP records. */
public final class PartPassportStore {
    private final Path directory;
    private final Map<String, PartBatch> batches = new LinkedHashMap<>();
    private final Map<String, PartPassport> passports = new LinkedHashMap<>();
    private final List<PartTest> tests = new ArrayList<>();
    private final List<PartRepairRecord> repairs = new ArrayList<>();
    private final List<String> audit = new ArrayList<>();

    public PartPassportStore(Path directory) {
        this.directory = directory;
        load();
    }

    public synchronized PartBatch createBatch(String code, String product, String supplier,
            PartBatch.SourceType source, PartBatch.QualityTier quality, String evidence, int warranty, String actor) {
        if (source == PartBatch.SourceType.OEM && (evidence == null || evidence.isBlank()))
            throw new IllegalArgumentException("OEM source requires a source evidence reference.");
        if (batches.values().stream().anyMatch(b -> b.batchCode().equalsIgnoreCase(code)))
            throw new IllegalArgumentException("Batch code already exists.");
        PartBatch batch = PartBatch.create(code, product, supplier, source, quality, evidence, warranty);
        batches.put(batch.batchId(), batch);
        PartPassport passport = PartPassport.create(batch.batchId());
        passports.put(passport.publicCode(), passport);
        audit(batch.batchId(), "BATCH_CREATED", "", batch.batchCode(), actor);
        try {
            persistAll();
        } catch (RuntimeException ex) {
            batches.remove(batch.batchId());
            passports.remove(passport.publicCode());
            audit.remove(audit.size() - 1);
            throw ex;
        }
        return batch;
    }

    public synchronized List<PartBatch> allBatches() {
        return batches.values().stream().sorted(Comparator.comparing(PartBatch::receivedAt).reversed()).toList();
    }
    public synchronized List<PartTest> testsFor(String batchId) {
        return tests.stream().filter(t -> t.batchId().equals(batchId)).toList();
    }
    public synchronized Optional<PartBatch> batch(String id) { return Optional.ofNullable(batches.get(id)); }
    public synchronized Optional<PartPassport> passportForBatch(String id) {
        return passports.values().stream().filter(p -> p.batchId().equals(id) && p.active()).findFirst();
    }
    public synchronized Optional<PartPassport> passport(String code) {
        PartPassport p = passports.get(code);
        return p == null || !p.active() ? Optional.empty() : Optional.of(p);
    }
    public synchronized void addTest(PartTest test, String actor) {
        PartBatch batch = batches.get(test.batchId());
        if (batch == null) throw new IllegalArgumentException("Batch not found.");
        if (batch.blocked() && test.status() == PartTest.Status.PASS)
            throw new IllegalArgumentException("A blocked batch cannot be marked as passed.");
        if (tests.stream().anyMatch(existing -> existing.batchId().equals(test.batchId())
                && existing.testType().equalsIgnoreCase(test.testType())))
            throw new IllegalArgumentException("This test type is already recorded for the batch.");
        tests.add(test);
        audit(test.batchId(), "TEST_" + test.status(), "", test.testType(), actor);
        try {
            persistAll();
        } catch (RuntimeException ex) {
            tests.remove(test);
            audit.remove(audit.size() - 1);
            throw ex;
        }
    }

    public synchronized PartBatch blockBatch(String batchId, String reason, String actor) {
        PartBatch current = batches.get(batchId);
        if (current == null) throw new IllegalArgumentException("Batch not found.");
        if (current.blocked()) return current;
        PartBatch blocked = current.withBlocked(true);
        batches.put(batchId, blocked);
        audit(batchId, "BATCH_BLOCKED", "", reason == null ? "" : reason, actor);
        try {
            persistAll();
        } catch (RuntimeException ex) {
            batches.put(batchId, current);
            audit.remove(audit.size() - 1);
            throw ex;
        }
        return blocked;
    }

    public synchronized List<PartRepairRecord> repairsForTickets(Set<String> ticketIds) {
        if (ticketIds == null || ticketIds.isEmpty()) return List.of();
        return repairs.stream().filter(r -> ticketIds.contains(r.ticketId()))
                .sorted(Comparator.comparing(PartRepairRecord::installedAt).reversed()).toList();
    }
    public synchronized PartRepairRecord linkRepair(String ticketId, String batchId, String technician,
            PartTest.Status postStatus, String notes, String actor) {
        PartBatch batch = batches.get(batchId);
        if (batch == null) throw new IllegalArgumentException("Batch not found.");
        if (batch.blocked()) throw new IllegalArgumentException("Blocked batch cannot be installed.");
        List<PartTest> batchTests = testsFor(batchId);
        if (batchTests.isEmpty() || batchTests.stream().noneMatch(t -> t.status() == PartTest.Status.PASS))
            throw new IllegalArgumentException("Record at least one passed test before installation.");
        if (batchTests.stream().anyMatch(t -> t.status() == PartTest.Status.FAIL))
            throw new IllegalArgumentException("Batch has a failed test and cannot be installed.");
        if (repairs.stream().anyMatch(r -> r.ticketId().equals(ticketId) && r.batchId().equals(batchId)))
            throw new IllegalArgumentException("This batch is already linked to that repair ticket.");
        PartRepairRecord record = PartRepairRecord.create(ticketId, batch, technician, postStatus, notes);
        repairs.add(record);
        audit(batchId, "REPAIR_LINKED", "", ticketId, actor);
        try {
            persistAll();
        } catch (RuntimeException ex) {
            repairs.remove(record);
            audit.remove(audit.size() - 1);
            throw ex;
        }
        return record;
    }
    public synchronized Optional<PublicPassport> publicPassport(String code) {
        PartPassport passport = passports.get(code);
        if (passport == null || !passport.active()) return Optional.empty();
        PartBatch batch = batches.get(passport.batchId());
        if (batch == null) return Optional.empty();
        return Optional.of(new PublicPassport(batch, testsFor(batch.batchId()), passport.createdAt()));
    }
    public record PublicPassport(PartBatch batch, List<PartTest> tests, Instant createdAt) {}

    private void audit(String batchId, String event, String oldValue, String newValue, String actor) {
        audit.add(String.join("\t", enc(batchId), enc(event), enc(oldValue), enc(newValue),
                enc(actor), Instant.now().toString()));
    }
    private static String enc(String v) { return Base64.getUrlEncoder().withoutPadding().encodeToString((v == null ? "" : v).getBytes(StandardCharsets.UTF_8)); }
    private static String dec(String v) { return new String(Base64.getUrlDecoder().decode(v), StandardCharsets.UTF_8); }
    private Path file(String name) { return directory.resolve(name); }

    private void load() {
        loadLines("part-batches.tsv", p -> {
            if (p.length != 10) return;
            PartBatch b = new PartBatch(dec(p[0]), dec(p[1]), dec(p[2]), dec(p[3]),
                    PartBatch.SourceType.valueOf(p[4]), PartBatch.QualityTier.valueOf(p[5]),
                    dec(p[6]), Integer.parseInt(p[7]), Instant.parse(p[8]), Boolean.parseBoolean(p[9]));
            batches.put(b.batchId(), b);
        });
        loadLines("part-passports.tsv", p -> {
            if (p.length != 4) return;
            PartPassport pp = new PartPassport(dec(p[0]), dec(p[1]), Instant.parse(p[2]), Boolean.parseBoolean(p[3]));
            passports.put(pp.publicCode(), pp);
        });
        loadLines("part-tests.tsv", p -> {
            if (p.length != 10) return;
            tests.add(new PartTest(dec(p[0]), dec(p[1]), dec(p[2]), dec(p[3]), dec(p[4]), dec(p[5]),
                    PartTest.Status.valueOf(p[6]), dec(p[7]), Instant.parse(p[8]), dec(p[9])));
        });
        loadLines("part-repairs.tsv", p -> {
            if (p.length != 8) return;
            repairs.add(new PartRepairRecord(dec(p[0]), dec(p[1]), dec(p[2]), dec(p[3]),
                    Instant.parse(p[4]), PartTest.Status.valueOf(p[5]), Instant.parse(p[6]), dec(p[7])));
        });
        loadLines("part-passport-audit.tsv", p -> { if (p.length == 6) audit.add(String.join("\t", p)); });
    }
    @FunctionalInterface private interface LineReader { void accept(String[] fields); }
    private void loadLines(String name, LineReader consumer) {
        Path path = file(name);
        if (!Files.exists(path)) return;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try { consumer.accept(line.split("\\t", -1)); }
                catch (RuntimeException malformed) { System.err.println("[PartPassportStore] Skipping malformed " + name + " record."); }
            }
        } catch (IOException ex) { System.err.println("[PartPassportStore] Could not read " + name + ": " + ex.getMessage()); }
    }
    private void persistAll() {
        try {
            Files.createDirectories(directory);
            write("part-batches.tsv", batches.values().stream().map(b -> String.join("\t",
                    enc(b.batchId()), enc(b.batchCode()), enc(b.productName()), enc(b.supplierName()),
                    b.sourceType().name(), b.qualityTier().name(), enc(b.sourceEvidenceReference()),
                    String.valueOf(b.warrantyDays()), b.receivedAt().toString(), String.valueOf(b.blocked()))).toList());
            write("part-passports.tsv", passports.values().stream().map(p -> String.join("\t",
                    enc(p.batchId()), enc(p.publicCode()), p.createdAt().toString(), String.valueOf(p.active()))).toList());
            write("part-tests.tsv", tests.stream().map(t -> String.join("\t",
                    enc(t.testId()), enc(t.batchId()), enc(t.testType()), enc(t.expectedCriteria()),
                    enc(t.measuredValue()), enc(t.unit()), t.status().name(), enc(t.testedBy()),
                    t.testedAt().toString(), enc(t.notes()))).toList());
            write("part-repairs.tsv", repairs.stream().map(r -> String.join("\t",
                    enc(r.recordId()), enc(r.ticketId()), enc(r.batchId()), enc(r.technician()),
                    r.installedAt().toString(), r.postInstallStatus().name(), r.warrantyEnd().toString(),
                    enc(r.notes()))).toList());
            write("part-passport-audit.tsv", audit);
        } catch (IOException ex) { throw new IllegalStateException("Part Passport data could not be saved.", ex); }
    }
    private void write(String name, List<String> lines) throws IOException {
        Path target = file(name), temp = file(name + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            for (String line : lines) { writer.write(line); writer.newLine(); }
        }
        try { Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
        catch (java.nio.file.AtomicMoveNotSupportedException ex) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}