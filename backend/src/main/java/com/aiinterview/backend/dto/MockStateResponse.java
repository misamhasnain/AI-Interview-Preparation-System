package com.aiinterview.backend.dto;

public record MockStateResponse(String sessionId, PracticeQuestionResponse question, int position,
                                int total, int remaining, boolean hasNext, boolean canGoBack) {
}