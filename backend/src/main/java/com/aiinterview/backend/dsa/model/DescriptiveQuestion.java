package com.aiinterview.backend.dsa.model;

/** Open-ended question (inheritance). Uses the parent's matches(). */
public class DescriptiveQuestion extends InterviewQuestion {

    public DescriptiveQuestion(long id, String text, String difficulty) {
        super(id, text, difficulty);
    }

    @Override
    public String getType() {
        return "DESCRIPTIVE";
    }

    @Override
    public String describe() {
        return "[DESCRIPTIVE/" + getDifficulty() + "] " + getText() + " (open-ended)";
    }
}
