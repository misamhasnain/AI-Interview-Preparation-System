package com.aiinterview.backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aiinterview.backend.dto.AnswerRequest;
import com.aiinterview.backend.dto.AnswerResult;
import com.aiinterview.backend.dto.AttemptHistoryResponse;
import com.aiinterview.backend.dto.PracticeOptionResponse;
import com.aiinterview.backend.dto.PracticeQuestionResponse;
import com.aiinterview.backend.dto.PracticeResultResponse;
import com.aiinterview.backend.dto.SubmitRequest;
import com.aiinterview.backend.entity.PracticeAttempt;
import com.aiinterview.backend.entity.Question;
import com.aiinterview.backend.entity.QuestionOption;
import com.aiinterview.backend.entity.QuestionType;
import com.aiinterview.backend.entity.User;
import com.aiinterview.backend.exception.ResourceNotFoundException;
import com.aiinterview.backend.repository.PracticeAttemptRepository;
import com.aiinterview.backend.repository.QuestionOptionRepository;
import com.aiinterview.backend.repository.QuestionRepository;
import com.aiinterview.backend.repository.UserRepository;

@Service
public class PracticeService {

    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;
    private final PracticeAttemptRepository attemptRepository;
    private final UserRepository userRepository;

    public PracticeService(QuestionRepository questionRepository,
                           QuestionOptionRepository optionRepository,
                           PracticeAttemptRepository attemptRepository,
                           UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.attemptRepository = attemptRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<PracticeQuestionResponse> getQuestions(Integer subcategoryId) {
        return questionRepository.findBySubcategoryId(subcategoryId).stream()
                .map(q -> new PracticeQuestionResponse(
                        q.getId(),
                        q.getSubcategory().getName(),
                        q.getDifficulty().getName(),
                        q.getType().name(),
                        q.getQuestionText(),
                        optionRepository.findByQuestionId(q.getId()).stream()
                                .map(o -> new PracticeOptionResponse(o.getId(), o.getOptionText()))
                                .toList()))
                .toList();
    }

    @Transactional
    public PracticeResultResponse submit(String email, SubmitRequest request) {
        User user = findUser(email);
        List<AnswerResult> results = new ArrayList<>();
        int mcqTotal = 0;
        int mcqCorrect = 0;

        for (AnswerRequest answer : request.answers()) {
            Question question = questionRepository.findById(answer.questionId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Question " + answer.questionId() + " not found"));

            if (question.getType() == QuestionType.MCQ) {
                if (answer.selectedOptionId() == null) {
                    throw new IllegalArgumentException(
                            "Question " + question.getId() + " needs a selected option");
                }
                List<QuestionOption> options = optionRepository.findByQuestionId(question.getId());
                QuestionOption selected = options.stream()
                        .filter(o -> o.getId().equals(answer.selectedOptionId()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Option does not belong to question " + question.getId()));
                Long correctId = options.stream()
                        .filter(QuestionOption::isCorrect)
                        .map(QuestionOption::getId)
                        .findFirst().orElse(null);

                boolean isCorrect = selected.isCorrect();
                attemptRepository.save(new PracticeAttempt(
                        user, question, selected.getId(), null, isCorrect));

                mcqTotal++;
                if (isCorrect) {
                    mcqCorrect++;
                }
                results.add(new AnswerResult(question.getId(), isCorrect, correctId,
                        question.getExplanation(), null));
            } else {
                if (answer.answerText() == null || answer.answerText().isBlank()) {
                    throw new IllegalArgumentException(
                            "Question " + question.getId() + " needs an answer text");
                }
                attemptRepository.save(new PracticeAttempt(
                        user, question, null, answer.answerText().trim(), null));
                results.add(new AnswerResult(question.getId(), null, null,
                        question.getExplanation(), question.getModelAnswer()));
            }
        }
        return new PracticeResultResponse(results.size(), mcqTotal, mcqCorrect, results);
    }

    @Transactional(readOnly = true)
    public List<AttemptHistoryResponse> history(String email) {
        User user = findUser(email);
        return attemptRepository.findByUserIdOrderByAttemptedAtDesc(user.getId()).stream()
                .map(a -> new AttemptHistoryResponse(
                        a.getId(),
                        a.getQuestion().getId(),
                        a.getQuestion().getQuestionText(),
                        a.getQuestion().getType().name(),
                        a.getCorrect(),
                        a.getAttemptedAt()))
                .toList();
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}