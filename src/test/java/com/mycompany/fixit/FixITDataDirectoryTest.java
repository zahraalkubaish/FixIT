package com.mycompany.fixit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FixITDataDirectoryTest {
    @TempDir Path temp;

    @Test
    void configuredDataDirectoryIsUsedConsistentlyForEveryLaunch() {
        String previous = System.getProperty("fixit.data.dir");
        try {
            System.setProperty("fixit.data.dir", temp.toString());
            assertEquals(temp.toAbsolutePath().normalize(), FixITDataDirectory.directory());
            assertEquals(temp.toAbsolutePath().normalize().resolve("part-batches.tsv"),
                    FixITDataDirectory.resolve("part-batches.tsv"));
        } finally {
            if (previous == null) System.clearProperty("fixit.data.dir");
            else System.setProperty("fixit.data.dir", previous);
        }
    }
}
