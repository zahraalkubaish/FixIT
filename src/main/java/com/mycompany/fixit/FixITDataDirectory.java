package com.mycompany.fixit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Stable per-user data location for FixIT. Existing project-local data is copied
 * once on first launch so changing the working directory cannot make records vanish.
 */
public final class FixITDataDirectory {
    private static final String[] LEGACY_FILES = {
        "repair-tickets.tsv", "part-batches.tsv", "part-passports.tsv",
        "part-tests.tsv", "part-repairs.tsv", "part-passport-audit.tsv"
    };

    private FixITDataDirectory() { }

    public static Path directory() {
        String configured = System.getProperty("fixit.data.dir");
        Path target = configured == null || configured.isBlank()
                ? Path.of(System.getProperty("user.home"), ".fixit", "data")
                : Path.of(configured).toAbsolutePath().normalize();
        migrateLegacyData(Path.of("data").toAbsolutePath().normalize(), target);
        return target;
    }

    public static Path resolve(String filename) {
        return directory().resolve(filename);
    }

    private static synchronized void migrateLegacyData(Path legacy, Path target) {
        if (legacy.equals(target) || !Files.isDirectory(legacy)) return;
        try {
            Files.createDirectories(target);
            for (String filename : LEGACY_FILES) {
                Path source = legacy.resolve(filename);
                Path destination = target.resolve(filename);
                if (Files.isRegularFile(source) && !Files.exists(destination)) {
                    Files.copy(source, destination, StandardCopyOption.COPY_ATTRIBUTES);
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("FixIT could not preserve existing data in its user data folder.", ex);
        }
    }
}
