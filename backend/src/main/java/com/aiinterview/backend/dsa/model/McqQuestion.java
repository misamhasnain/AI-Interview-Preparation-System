package com.aiinterview.backend.dsa.model;

import java.util.List;
import java.util.Locale;

/** Multiple choice question (inheritance). Also searches its options (overridden matches). */
public class McqQuestion extends InterviewQuestion {

    private final List<String> options;

    public McqQuestion(long id, String text, String difficulty, List<String> options) {
        super(id, text, difficulty);
        this.options = List.copyOf(options);
    }

    public List<String> getOptions() {
        return options;
    }

    @Override
    public String getType() {
        return "MCQ";
    }

    @Override
    public String describe() {
        return "[MCQ/" + getDifficulty() + "] " + getText() + " (" + options.size() + " options)";
    }

    @Override
    public boolean matches(String keyword) {
        if (super.matches(keyword)) {
            return true;
        }
        if (keyword == null || keyword.isBlank()) {
            return false;
        }
        String k = keyword.trim().toLowerCase(Locale.ROOT);
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).contains(k)) {
                return true;
            }
        }
        return false;
    }
}
