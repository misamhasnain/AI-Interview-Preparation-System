package com.aiinterview.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aiinterview.backend.dto.SubcategoryRequest;
import com.aiinterview.backend.dto.SubcategoryResponse;
import com.aiinterview.backend.entity.Category;
import com.aiinterview.backend.entity.Subcategory;
import com.aiinterview.backend.exception.ResourceNotFoundException;
import com.aiinterview.backend.repository.CategoryRepository;
import com.aiinterview.backend.repository.SubcategoryRepository;

@Service
public class SubcategoryService {

    private final SubcategoryRepository subcategoryRepository;
    private final CategoryRepository categoryRepository;

    public SubcategoryService(SubcategoryRepository subcategoryRepository,
                              CategoryRepository categoryRepository) {
        this.subcategoryRepository = subcategoryRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<SubcategoryResponse> findByCategory(Integer categoryId) {
        return subcategoryRepository.findByCategoryId(categoryId).stream()
                .map(s -> new SubcategoryResponse(s.getId(), s.getCategory().getId(),
                        s.getName(), s.getDescription()))
                .toList();
    }

    @Transactional
    public SubcategoryResponse create(Integer categoryId, SubcategoryRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Subcategory saved = subcategoryRepository.save(
                new Subcategory(category, request.name().trim(), request.description()));
        return new SubcategoryResponse(saved.getId(), category.getId(),
                saved.getName(), saved.getDescription());
    }
}