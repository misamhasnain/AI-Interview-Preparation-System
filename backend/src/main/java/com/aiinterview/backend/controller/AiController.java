package com.aiinterview.backend.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aiinterview.backend.dto.FeedbackRequest;
import com.aiinterview.backend.dto.FeedbackResponse;
import com.aiinterview.backend.service.AiService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/feedback")
    public FeedbackResponse feedback(@Valid @RequestBody FeedbackRequest request) {
        return aiService.feedback(request);
    }
}