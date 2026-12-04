package com.aiinterview.backend.dto;

import jakarta.validation.constraints.NotNull;

public record AnswerRequest(
        @NotNull(message = "Question id is required")
        Long questionId,

        Long selectedOptionId,

        String answerText) {
}