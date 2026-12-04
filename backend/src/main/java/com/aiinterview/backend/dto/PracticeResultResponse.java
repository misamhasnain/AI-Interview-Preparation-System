package com.aiinterview.backend.dto;

import java.util.List;

public record PracticeResultResponse(
        int totalAnswers,
        int mcqTotal,
        int mcqCorrect,
        List<AnswerResult> results) {
}