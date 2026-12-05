package com.aiinterview.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FeedbackRequest(
        @NotNull(message = "Question id is required")
        Long questionId,

        @NotBlank(message = "Answer is required")
        @Size(max = 4000, message = "Answer must be at most 4000 characters")
        String answerText) {
}