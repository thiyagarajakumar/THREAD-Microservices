
package com.thread.searchservice.controller;

import com.thread.searchservice.entity.SearchHistory;
import com.thread.searchservice.service.SearchHistoryService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search/history")
public class SearchHistoryController {

    private final SearchHistoryService searchHistoryService;

    public SearchHistoryController(
            SearchHistoryService searchHistoryService) {
        this.searchHistoryService = searchHistoryService;
    }

    // Save search history
    @PostMapping
    public ResponseEntity<SearchHistory> saveSearch(
            @RequestParam Long userId,
            @RequestParam String q) {

        if (userId == null || userId <= 0 ||
                q == null || q.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        SearchHistory history =
                searchHistoryService.saveSearch(userId, q.trim());

        return ResponseEntity.ok(history);
    }

    // Get user's search history
    @GetMapping
    public ResponseEntity<List<SearchHistory>> getSearchHistory(
            @RequestParam Long userId) {

        if (userId == null || userId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                searchHistoryService.getSearchHistory(userId));
    }

    // Delete one search history entry
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSearchHistory(
            @PathVariable Long id,
            @RequestParam Long userId) {

        if (id <= 0 || userId == null || userId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        searchHistoryService.deleteSearchHistory(id, userId);

        return ResponseEntity.noContent().build();
    }

    // Clear all search history
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearSearchHistory(
            @RequestParam Long userId) {

        if (userId == null || userId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        searchHistoryService.clearSearchHistory(userId);

        return ResponseEntity.noContent().build();
    }
}
