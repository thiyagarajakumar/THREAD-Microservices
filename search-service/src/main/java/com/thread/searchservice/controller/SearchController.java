
package com.thread.searchservice.controller;

import com.thread.searchservice.entity.SearchDocument;
import com.thread.searchservice.service.SearchService;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    // Search posts with keyword, type filter and pagination
    @GetMapping
    public ResponseEntity<?> searchPosts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        try {
            Page<SearchDocument> results =
                    searchService.searchPosts(q, type, page, size);

            return ResponseEntity.ok(results);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Get title suggestions
    @GetMapping("/suggestions")
    public ResponseEntity<?> getSuggestions(
            @RequestParam("q") String keyword) {

        try {
            List<String> suggestions =
                    searchService.getSuggestions(keyword);

            return ResponseEntity.ok(suggestions);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Health check
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {

        return ResponseEntity.ok(
                Map.of(
                        "service", "search-service",
                        "status", "UP"
                )
        );
    }
}
