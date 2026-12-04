package com.aiinterview.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aiinterview.backend.dto.OptionRequest;
import com.aiinterview.backend.dto.OptionResponse;
import com.aiinterview.backend.dto.QuestionRequest;
import com.aiinterview.backend.dto.QuestionResponse;
import com.aiinterview.backend.entity.DifficultyLevel;
import com.aiinterview.backend.entity.Question;
import com.aiinterview.backend.entity.QuestionOption;
import com.aiinterview.backend.entity.QuestionSource;
import com.aiinterview.backend.entity.QuestionType;
import com.aiinterview.backend.entity.Subcategory;
import com.aiinterview.backend.exception.ResourceNotFoundException;
import com.aiinterview.backend.repository.DifficultyLevelRepository;
import com.aiinterview.backend.repository.QuestionOptionRepository;
import com.aiinterview.backend.repository.QuestionRepository;
import com.aiinterview.backend.repository.SubcategoryRepository;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final DifficultyLevelRepository difficultyRepository;

    public QuestionService(QuestionRepository questionRepository,
                           QuestionOptionRepository optionRepository,
                           SubcategoryRepository subcategoryRepository,
                           DifficultyLevelRepository difficultyRepository) {
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.difficultyRepository = difficultyRepository;
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> findBySubcategory(Integer subcategoryId) {
        return questionRepository.findBySubcategoryId(subcategoryId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public QuestionResponse findById(Long id) {
        return toResponse(getQuestion(id));
    }

    @Transactional
    public QuestionResponse create(QuestionRequest request) {
        validateOptions(request);
        Subcategory subcategory = getSubcategory(request.subcategoryId());
        DifficultyLevel difficulty = getDifficulty(request.difficultyId());

        Question saved = questionRepository.save(new Question(
                subcategory, difficulty, request.type(),
                request.questionText().trim(), request.modelAnswer(),
                request.explanation(), QuestionSource.ADMIN));
        saveOptions(saved, request);
        return toResponse(saved);
    }

    @Transactional
    public QuestionResponse update(Long id, QuestionRequest request) {
        validateOptions(request);
        Question question = getQuestion(id);
        question.setSubcategory(getSubcategory(request.subcategoryId()));
        question.setDifficulty(getDifficulty(request.difficultyId()));
        question.setType(request.type());
        question.setQuestionText(request.questionText().trim());
        question.setModelAnswer(request.modelAnswer());
        question.setExplanation(request.explanation());

        optionRepository.deleteAll(optionRepository.findByQuestionId(id));
        optionRepository.flush();
        saveOptions(question, request);
        return toResponse(question);
    }

    @Transactional
    public void delete(Long id) {
        Question question = getQuestion(id);
        optionRepository.deleteAll(optionRepository.findByQuestionId(id));
        questionRepository.delete(question);
    }

    private void validateOptions(QuestionRequest request) {
        if (request.type() == QuestionType.MCQ) {
            List<OptionRequest> options = request.options();
            if (options == null || options.size() < 2) {
                throw new IllegalArgumentException("MCQ needs at least 2 options");
            }
            long correct = options.stream().filter(OptionRequest::correct).count();
            if (correct != 1) {
                throw new IllegalArgumentException("MCQ needs exactly 1 correct option");
            }
        }
    }

    private void saveOptions(Question question, QuestionRequest request) {
        if (request.type() == QuestionType.MCQ && request.options() != null) {
            for (OptionRequest o : request.options()) {
                optionRepository.save(new QuestionOption(question, o.text().trim(), o.correct()));
            }
        }
    }

    private Question getQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
    }

    private Subcategory getSubcategory(Integer id) {
        return subcategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subcategory not found"));
    }

    private DifficultyLevel getDifficulty(Byte id) {
        return difficultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Difficulty not found"));
    }

    private QuestionResponse toResponse(Question q) {
        List<OptionResponse> options = optionRepository.findByQuestionId(q.getId()).stream()
                .map(o -> new OptionResponse(o.getId(), o.getOptionText(), o.isCorrect()))
                .toList();
        return new QuestionResponse(q.getId(), q.getSubcategory().getId(),
                q.getSubcategory().getName(), q.getDifficulty().getName(),
                q.getType().name(), q.getQuestionText(), q.getModelAnswer(),
                q.getExplanation(), q.getSource().name(), options);
    }
}