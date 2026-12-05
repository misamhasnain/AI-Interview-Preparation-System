package com.aiinterview.backend.service;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aiinterview.backend.dsa.QuestionIndex;
import com.aiinterview.backend.dsa.model.InterviewQuestion;
import com.aiinterview.backend.dto.QuestionSearchItem;
import com.aiinterview.backend.dto.SearchResponse;
import com.aiinterview.backend.entity.Question;
import com.aiinterview.backend.repository.QuestionRepository;

/** Builds a Binary Search Tree of all questions and answers sorted / prefix / keyword searches from it. */
@Service
public class QuestionSearchService {

    private final QuestionRepository questionRepository;
    private final QuestionMapper mapper;

    public QuestionSearchService(QuestionRepository questionRepository, QuestionMapper mapper) {
        this.questionRepository = questionRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public SearchResponse search(String mode, String query) {
        String m = mode == null ? "all" : mode.trim().toLowerCase(Locale.ROOT);

        QuestionIndex index = new QuestionIndex();
        Map<Long, Question> byId = new HashMap<>();
        for (Question q : questionRepository.findAll()) {
            byId.put(q.getId(), q);
            index.add(mapper.toDomain(q));
        }

        List<InterviewQuestion> found = switch (m) {
            case "all" -> index.allSorted();
            case "prefix" -> index.searchByPrefix(requireQuery(query));
            case "keyword" -> index.searchByKeyword(requireQuery(query));
            default -> throw new IllegalArgumentException("mode must be all, prefix or keyword");
        };

        List<QuestionSearchItem> items = found.stream()
                .map(f -> {
                    Question e = byId.get(f.getId());
                    return new QuestionSearchItem(f.getId(), f.getText(), f.getType(), f.getDifficulty(),
                            e.getSubcategory().getId(), e.getSubcategory().getName());
                })
                .toList();

        return new SearchResponse(m, query == null ? "" : query, index.size(), index.height(), items);
    }

    private String requireQuery(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search text is required");
        }
        return query;
    }
}