package com.aiinterview.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "practice_attempts")
public class PracticeAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "selected_option_id")
    private Long selectedOptionId;

    @Column(name = "answer_text", columnDefinition = "text")
    private String answerText;

    // null for descriptive answers (they are not auto-graded)
    @Column(name = "is_correct")
    private Boolean correct;

    // The database fills this column, so Java never writes it.
    @Column(name = "attempted_at", insertable = false, updatable = false)
    private LocalDateTime attemptedAt;

    protected PracticeAttempt() {
    }

    public PracticeAttempt(User user, Question question, Long selectedOptionId,
                           String answerText, Boolean correct) {
        this.user = user;
        this.question = question;
        this.selectedOptionId = selectedOptionId;
        this.answerText = answerText;
        this.correct = correct;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Question getQuestion() { return question; }
    public Long getSelectedOptionId() { return selectedOptionId; }
    public String getAnswerText() { return answerText; }
    public Boolean getCorrect() { return correct; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
}