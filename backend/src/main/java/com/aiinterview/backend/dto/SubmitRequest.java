package com.aiinterview.backend.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record SubmitRequest(
        @NotEmpty(message = "At least one answer is required")
        @Valid
        List<AnswerRequest> answers) {
}