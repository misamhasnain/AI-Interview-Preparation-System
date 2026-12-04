package com.aiinterview.backend.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aiinterview.backend.dto.AttemptHistoryResponse;
import com.aiinterview.backend.dto.PracticeQuestionResponse;
import com.aiinterview.backend.dto.PracticeResultResponse;
import com.aiinterview.backend.dto.SubmitRequest;
import com.aiinterview.backend.service.PracticeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    private final PracticeService practiceService;

    public PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    @GetMapping("/questions")
    public List<PracticeQuestionResponse> questions(@RequestParam Integer subcategoryId) {
        return practiceService.getQuestions(subcategoryId);
    }

    @PostMapping("/submit")
    public PracticeResultResponse submit(Authentication authentication,
                                         @Valid @RequestBody SubmitRequest request) {
        return practiceService.submit(authentication.getName(), request);
    }

    @GetMapping("/history")
    public List<AttemptHistoryResponse> history(Authentication authentication) {
        return practiceService.history(authentication.getName());
    }
}