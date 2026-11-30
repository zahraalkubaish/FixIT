package com.mycompany.fixit;

import java.util.List;

/** Safe, entry-level workflows tied to products already present in FixIT inventory. */
public final class RepairGuideCatalog {
    private RepairGuideCatalog() {}

    public static List<RepairGuide> getAll() {
        return List.of(
            new RepairGuide(
                "Upgrade an SSD",
                "Beginner",
                "20–30 min",
                "Prepare for a storage upgrade with the right tools and an ESD-aware workspace.",
                "Power the device off and disconnect its charger before opening it. If the battery is swollen or damaged, stop and refer the device to a qualified technician.",
                List.of(
                    "Back up important files and confirm the replacement drive is compatible with the device.",
                    "Shut down fully, unplug the charger, and work on a clean, static-safe surface.",
                    "Use the correct screwdriver and keep screws organized as the cover is removed.",
                    "Follow the device manufacturer's service instructions for drive replacement.",
                    "Reassemble the device and verify that the drive is detected before restoring data."
                ),
                List.of("Precision Screwdriver Kit", "Anti-Static Wrist Strap", "ESD Repair Mat", "SSD 512GB")
            ),
            new RepairGuide(
                "Improve cooling and airflow",
                "Beginner",
                "10–15 min",
                "Start with safe maintenance steps that can reduce dust buildup and improve airflow.",
                "Do not open a power supply, touch exposed electrical components, or use liquids inside a powered device.",
                List.of(
                    "Shut down the computer and disconnect power.",
                    "Place the device on a stable, well-lit surface.",
                    "Use short, controlled bursts of compressed air according to the device manufacturer's guidance.",
                    "Keep fans from free-spinning while cleaning and avoid directing debris deeper into the device.",
                    "Reconnect power and check that vents are unobstructed."
                ),
                List.of("Compressed Air Duster", "Anti-Static Wrist Strap")
            ),
            new RepairGuide(
                "Build and test an Ethernet cable",
                "Intermediate",
                "15–25 min",
                "Prepare a wired network cable and verify its pinout with a cable tester.",
                "Use cable tools carefully and keep fingers clear of the cutting and crimping mechanism.",
                List.of(
                    "Measure and cut the cable to the required length.",
                    "Strip only the outer jacket without nicking the twisted pairs.",
                    "Arrange conductors consistently using the same wiring standard at both ends.",
                    "Insert the conductors fully and crimp the connector.",
                    "Test the completed cable and correct any open, crossed, or shorted pairs."
                ),
                List.of("RJ45 Crimping Tool", "Network Cable Tester", "Ethernet Cable")
            ),
            new RepairGuide(
                "Basic external power checks",
                "Beginner",
                "5–10 min",
                "Troubleshoot common charging issues without opening the power adapter or device.",
                "Never open a charger or power supply. Do not probe live mains equipment. Refer damaged, hot, sparking, or burnt-smelling equipment to a qualified technician.",
                List.of(
                    "Inspect the cable and adapter exterior for visible damage.",
                    "Try a known-good wall outlet and confirm the connection is secure.",
                    "Check the device charging port for visible debris without inserting metal objects.",
                    "If available, test with a compatible manufacturer-approved charger.",
                    "Stop using the equipment if it overheats, sparks, or smells burnt."
                ),
                List.of("Digital Multimeter", "Charger")
            )
        );
    }
}
