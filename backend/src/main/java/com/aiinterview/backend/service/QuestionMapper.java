package com.aiinterview.backend.service;

import java.util.List;

import org.springframework.stereotype.Component;

import com.aiinterview.backend.dsa.model.DescriptiveQuestion;
import com.aiinterview.backend.dsa.model.InterviewQuestion;
import com.aiinterview.backend.dsa.model.McqQuestion;
import com.aiinterview.backend.entity.Question;
import com.aiinterview.backend.entity.QuestionOption;
import com.aiinterview.backend.entity.QuestionType;
import com.aiinterview.backend.repository.QuestionOptionRepository;

/** Converts a database Question into the matching domain object (MCQ or descriptive). */
@Component
public class QuestionMapper {

    private final QuestionOptionRepository optionRepository;

    public QuestionMapper(QuestionOptionRepository optionRepository) {
        this.optionRepository = optionRepository;
    }

    public InterviewQuestion toDomain(Question q) {
        String difficulty = q.getDifficulty().getName();
        if (q.getType() == QuestionType.MCQ) {
            List<String> options = optionRepository.findByQuestionId(q.getId()).stream()
                    .map(QuestionOption::getOptionText)
                    .toList();
            return new McqQuestion(q.getId(), q.getQuestionText(), difficulty, options);
        }
        return new DescriptiveQuestion(q.getId(), q.getQuestionText(), difficulty);
    }
}