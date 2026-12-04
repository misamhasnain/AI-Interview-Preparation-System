package com.aiinterview.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aiinterview.backend.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
}