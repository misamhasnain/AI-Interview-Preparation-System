package com.aiinterview.backend.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aiinterview.backend.dsa.EmptyStructureException;
import com.aiinterview.backend.dsa.MockInterviewSession;
import com.aiinterview.backend.dsa.model.InterviewQuestion;
import com.aiinterview.backend.dto.MockStateResponse;
import com.aiinterview.backend.dto.PracticeOptionResponse;
import com.aiinterview.backend.dto.PracticeQuestionResponse;
import com.aiinterview.backend.entity.Question;
import com.aiinterview.backend.exception.ResourceNotFoundException;
import com.aiinterview.backend.repository.QuestionOptionRepository;
import com.aiinterview.backend.repository.QuestionRepository;

/**
 * Runs mock interviews. Each interview is a MockInterviewSession:
 * a Queue gives the questions in FIFO order, and Stacks let the student go back and forward.
 * Sessions live in memory, so they are lost when the server restarts.
 */
@Service
public class MockInterviewService {

    private static final int DEFAULT_LIMIT = 5;
    private static final int MAX_LIMIT = 20;

    private static final class Holder {
        private final String owner;
        private final MockInterviewSession session;
        private final Map<Long, PracticeQuestionResponse> responses;

        Holder(String owner, MockInterviewSession session, Map<Long, PracticeQuestionResponse> responses) {
            this.owner = owner;
            this.session = session;
            this.responses = responses;
        }
    }

    private final Map<String, Holder> sessions = new ConcurrentHashMap<>();
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;
    private final QuestionMapper mapper;

    public MockInterviewService(QuestionRepository questionRepository,
                                QuestionOptionRepository optionRepository,
                                QuestionMapper mapper) {
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public MockStateResponse start(String email, Integer subcategoryId, Integer limit) {
        int count = limit == null ? DEFAULT_LIMIT : Math.max(1, Math.min(limit, MAX_LIMIT));
        List<Question> pool = new ArrayList<>(subcategoryId == null
                ? questionRepository.findAll()
                : questionRepository.findBySubcategoryId(subcategoryId));
        if (pool.isEmpty()) {
            throw new ResourceNotFoundException("No questions available for a mock interview");
        }
        Collections.shuffle(pool);
        List<Question> chosen = pool.subList(0, Math.min(count, pool.size()));

        List<InterviewQuestion> domain = new ArrayList<>();
        Map<Long, PracticeQuestionResponse> responses = new HashMap<>();
        for (Question q : chosen) {
            domain.add(mapper.toDomain(q));
            responses.put(q.getId(), toResponse(q));
        }

        MockInterviewSession session = new MockInterviewSession(domain);
        session.next();
        String id = UUID.randomUUID().toString();
        Holder holder = new Holder(email, session, responses);
        sessions.put(id, holder);
        return state(id, holder);
    }

    public MockStateResponse current(String email, String sessionId) {
        Holder holder = find(email, sessionId);
        synchronized (holder) {
            return state(sessionId, holder);
        }
    }

    public MockStateResponse next(String email, String sessionId) {
        Holder holder = find(email, sessionId);
        synchronized (holder) {
            try {
                holder.session.next();
            } catch (EmptyStructureException e) {
                throw new IllegalArgumentException(e.getMessage());
            }
            return state(sessionId, holder);
        }
    }

    public MockStateResponse previous(String email, String sessionId) {
        Holder holder = find(email, sessionId);
        synchronized (holder) {
            try {
                holder.session.previous();
            } catch (EmptyStructureException e) {
                throw new IllegalArgumentException(e.getMessage());
            }
            return state(sessionId, holder);
        }
    }

    private Holder find(String email, String sessionId) {
        Holder holder = sessions.get(sessionId);
        if (holder == null || !holder.owner.equals(email)) {
            throw new ResourceNotFoundException("Mock interview not found");
        }
        return holder;
    }

    private MockStateResponse state(String sessionId, Holder holder) {
        MockInterviewSession s = holder.session;
        return new MockStateResponse(
                sessionId,
                holder.responses.get(s.current().getId()),
                s.visited().size() + 1,
                s.total(),
                s.remaining(),
                s.hasNext(),
                s.canGoBack());
    }

    /** Same shape as the practice page, so the correct answer is never sent to the browser. */
    private PracticeQuestionResponse toResponse(Question q) {
        return new PracticeQuestionResponse(
                q.getId(),
                q.getSubcategory().getName(),
                q.getDifficulty().getName(),
                q.getType().name(),
                q.getQuestionText(),
                optionRepository.findByQuestionId(q.getId()).stream()
                        .map(o -> new PracticeOptionResponse(o.getId(), o.getOptionText()))
                        .toList());
    }
}