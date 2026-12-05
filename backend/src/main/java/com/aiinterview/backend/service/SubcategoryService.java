package com.aiinterview.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aiinterview.backend.dto.SubcategoryResponse;
import com.aiinterview.backend.repository.SubcategoryRepository;

@Service
public class SubcategoryService {

    private final SubcategoryRepository subcategoryRepository;

    public SubcategoryService(SubcategoryRepository subcategoryRepository) {
        this.subcategoryRepository = subcategoryRepository;
    }

    @Transactional(readOnly = true)
    public List<SubcategoryResponse> findByCategory(Integer categoryId) {
        return subcategoryRepository.findByCategoryId(categoryId).stream()
                .map(s -> new SubcategoryResponse(s.getId(), s.getCategory().getId(),
                        s.getName(), s.getDescription()))
                .toList();
    }
}