package com.aiinterview.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aiinterview.backend.dto.SearchResponse;
import com.aiinterview.backend.service.QuestionSearchService;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final QuestionSearchService searchService;

    public SearchController(QuestionSearchService searchService) {
        this.searchService = searchService;
    }

    /** mode = all (A-Z list), prefix, or keyword */
    @GetMapping("/questions")
    public SearchResponse search(@RequestParam(defaultValue = "all") String mode,
                                 @RequestParam(required = false) String q) {
        return searchService.search(mode, q);
    }
}