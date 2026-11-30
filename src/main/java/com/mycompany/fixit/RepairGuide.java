package com.mycompany.fixit;

import java.util.List;

/** A curated repair workflow and the products needed to prepare for it. */
public final class RepairGuide {
    private final String title;
    private final String level;
    private final String duration;
    private final String summary;
    private final String safetyNote;
    private final List<String> steps;
    private final List<String> kitItems;

    public RepairGuide(String title, String level, String duration, String summary,
                       String safetyNote, List<String> steps, List<String> kitItems) {
        this.title = title;
        this.level = level;
        this.duration = duration;
        this.summary = summary;
        this.safetyNote = safetyNote;
        this.steps = List.copyOf(steps);
        this.kitItems = List.copyOf(kitItems);
    }

    public String getTitle() { return title; }
    public String getLevel() { return level; }
    public String getDuration() { return duration; }
    public String getSummary() { return summary; }
    public String getSafetyNote() { return safetyNote; }
    public List<String> getSteps() { return steps; }
    public List<String> getKitItems() { return kitItems; }
}
