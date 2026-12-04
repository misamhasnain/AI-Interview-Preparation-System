package com.aiinterview.backend.dto;

import java.util.List;

public record QuestionResponse(
        Long id,
        Integer subcategoryId,
        String subcategoryName,
        String difficulty,
        String type,
        String questionText,
        String modelAnswer,
        String explanation,
        String source,
        List<OptionResponse> options) {
}