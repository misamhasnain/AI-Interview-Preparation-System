package com.aiinterview.backend.dto;

public record AnswerResult(
        Long questionId,
        Boolean correct,
        Long correctOptionId,
        String explanation,
        String modelAnswer) {
}