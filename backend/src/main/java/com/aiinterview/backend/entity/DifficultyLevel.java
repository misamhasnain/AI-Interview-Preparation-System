package com.aiinterview.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "difficulty_levels")
public class DifficultyLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Byte id;

    @Column(nullable = false, length = 20)
    private String name;

    @Column(name = "level_order", nullable = false)
    private Byte levelOrder;

    protected DifficultyLevel() {
    }

    public DifficultyLevel(String name, Byte levelOrder) {
        this.name = name;
        this.levelOrder = levelOrder;
    }

    public Byte getId() { return id; }
    public String getName() { return name; }
    public Byte getLevelOrder() { return levelOrder; }
}