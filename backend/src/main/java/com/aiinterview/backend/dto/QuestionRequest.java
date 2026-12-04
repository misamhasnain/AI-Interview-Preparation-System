package com.aiinterview.backend.dto;

import java.util.List;

import com.aiinterview.backend.entity.QuestionType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record QuestionRequest(
        @NotNull(message = "Subcategory is required")
        Integer subcategoryId,

        @NotNull(message = "Difficulty is required")
        Byte difficultyId,

        @NotNull(message = "Type is required")
        QuestionType type,

        @NotBlank(message = "Question text is required")
        String questionText,

        String modelAnswer,

        String explanation,

        @Valid
        List<OptionRequest> options) {
}