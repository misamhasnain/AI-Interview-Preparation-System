package com.aiinterview.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aiinterview.backend.dto.DifficultyResponse;
import com.aiinterview.backend.repository.DifficultyLevelRepository;

@RestController
@RequestMapping("/api/difficulties")
public class DifficultyController {

    private final DifficultyLevelRepository repository;

    public DifficultyController(DifficultyLevelRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<DifficultyResponse> list() {
        return repository.findAll().stream()
                .sorted((a, b) -> Byte.compare(a.getLevelOrder(), b.getLevelOrder()))
                .map(d -> new DifficultyResponse(d.getId(), d.getName()))
                .toList();
    }
}