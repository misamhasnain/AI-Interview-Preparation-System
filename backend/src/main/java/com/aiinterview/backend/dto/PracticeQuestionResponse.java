package com.aiinterview.backend.dto;

import java.util.List;

public record PracticeQuestionResponse(
        Long id,
        String subcategoryName,
        String difficulty,
        String type,
        String questionText,
        List<PracticeOptionResponse> options) {
}