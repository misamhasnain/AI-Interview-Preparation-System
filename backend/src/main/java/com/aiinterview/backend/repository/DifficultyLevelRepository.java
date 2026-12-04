package com.aiinterview.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aiinterview.backend.entity.DifficultyLevel;

public interface DifficultyLevelRepository extends JpaRepository<DifficultyLevel, Byte> {

    Optional<DifficultyLevel> findByName(String name);
}