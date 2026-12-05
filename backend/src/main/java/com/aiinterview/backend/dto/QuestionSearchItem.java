package com.aiinterview.backend.dto;

public record QuestionSearchItem(Long id, String questionText, String type, String difficulty,
                                 Integer subcategoryId, String subcategoryName) {
}
