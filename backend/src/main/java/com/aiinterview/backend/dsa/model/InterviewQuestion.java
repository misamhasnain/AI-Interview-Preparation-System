package com.aiinterview.backend.dsa.model;

import java.util.Locale;

/**
 * Abstract parent of every question type. Fields are private and final (encapsulation);
 * subclasses must define their own type and description (abstraction).
 */
public abstract class InterviewQuestion implements Searchable {

    private final long id;
    private final String text;
    private final String difficulty;

    protected InterviewQuestion(long id, String text, String difficulty) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question text is required");
        }
        this.id = id;
        this.text = text.trim();
        this.difficulty = difficulty == null ? "" : difficulty;
    }

    public long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public abstract String getType();

    public abstract String describe();

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return false;
        }
        return text.toLowerCase(Locale.ROOT).contains(keyword.trim().toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return describe();
    }
}
