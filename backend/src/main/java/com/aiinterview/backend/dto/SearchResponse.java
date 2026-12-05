package com.aiinterview.backend.dto;

import java.util.List;

public record SearchResponse(String mode, String query, int treeSize, int treeHeight,
                             List<QuestionSearchItem> results) {
}

