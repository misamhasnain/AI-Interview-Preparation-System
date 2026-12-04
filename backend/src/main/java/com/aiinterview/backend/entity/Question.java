package com.aiinterview.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "subcategory_id", nullable = false)
    private Subcategory subcategory;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "difficulty_id", nullable = false)
    private DifficultyLevel difficulty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "enum('MCQ','DESCRIPTIVE')")
    private QuestionType type;

    @Column(name = "question_text", nullable = false, columnDefinition = "text")
    private String questionText;

    @Column(name = "model_answer", columnDefinition = "text")
    private String modelAnswer;

    @Column(columnDefinition = "text")
    private String explanation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "enum('ADMIN','AI')")
    private QuestionSource source = QuestionSource.ADMIN;

    // The database fills this column, so Java never writes it.
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Question() {
    }

    public Question(Subcategory subcategory, DifficultyLevel difficulty, QuestionType type,
                    String questionText, String modelAnswer, String explanation, QuestionSource source) {
        this.subcategory = subcategory;
        this.difficulty = difficulty;
        this.type = type;
        this.questionText = questionText;
        this.modelAnswer = modelAnswer;
        this.explanation = explanation;
        this.source = source;
    }

    public Long getId() { return id; }
    public Subcategory getSubcategory() { return subcategory; }
    public DifficultyLevel getDifficulty() { return difficulty; }
    public QuestionType getType() { return type; }
    public String getQuestionText() { return questionText; }
    public String getModelAnswer() { return modelAnswer; }
    public String getExplanation() { return explanation; }
    public QuestionSource getSource() { return source; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setSubcategory(Subcategory subcategory) { this.subcategory = subcategory; }
    public void setDifficulty(DifficultyLevel difficulty) { this.difficulty = difficulty; }
    public void setType(QuestionType type) { this.type = type; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public void setModelAnswer(String modelAnswer) { this.modelAnswer = modelAnswer; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}