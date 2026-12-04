package com.aiinterview.backend.dto;

import java.time.LocalDateTime;

public record AttemptHistoryResponse(
        Long id,
        Long questionId,
        String questionText,
        String type,
        Boolean correct,
        LocalDateTime attemptedAt) {
}