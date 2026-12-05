package com.aiinterview.backend.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aiinterview.backend.dto.MockStateResponse;
import com.aiinterview.backend.service.MockInterviewService;

@RestController
@RequestMapping("/api/mock")
public class MockInterviewController {

    private final MockInterviewService mockService;

    public MockInterviewController(MockInterviewService mockService) {
        this.mockService = mockService;
    }

    @PostMapping("/start")
    public MockStateResponse start(Principal principal,
                                   @RequestParam(required = false) Integer subcategoryId,
                                   @RequestParam(required = false) Integer limit) {
        return mockService.start(principal.getName(), subcategoryId, limit);
    }

    @GetMapping("/{sessionId}")
    public MockStateResponse current(Principal principal, @PathVariable String sessionId) {
        return mockService.current(principal.getName(), sessionId);
    }

    @PostMapping("/{sessionId}/next")
    public MockStateResponse next(Principal principal, @PathVariable String sessionId) {
        return mockService.next(principal.getName(), sessionId);
    }

    @PostMapping("/{sessionId}/previous")
    public MockStateResponse previous(Principal principal, @PathVariable String sessionId) {
        return mockService.previous(principal.getName(), sessionId);
    }
}