package com.thread.feed.controller;

import com.thread.feed.dto.FollowingUsersResponse;
import com.thread.feed.dto.ForYouUsersResponse;
import com.thread.feed.service.FeedService;

import jakarta.validation.constraints.Min;

import com.thread.feed.dto.ForYouUsersResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feeds")
@Validated
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping("/following")
    public ResponseEntity<FollowingUsersResponse> getFollowingFeed(
            @RequestParam @Min(1) Long userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {

        return ResponseEntity.ok(
                feedService.getFollowingFeed(userId, page, size)
        );
    }

    @GetMapping("/for-you")
public ResponseEntity<ForYouUsersResponse> getForYouFeed(
        @RequestParam @Min(1) Long userId,
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "10") @Min(1) int size) {

    return ResponseEntity.ok(
            feedService.getForYouFeed(userId, page, size)
    );
}
    @GetMapping("/recent")
    public ResponseEntity<String> getRecentFeed(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {

        return ResponseEntity.ok(
                feedService.getRecentFeed(page, size)
        );
    }

    @GetMapping("/trending")
    public ResponseEntity<String> getTrendingFeed(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {

        return ResponseEntity.ok(
                feedService.getTrendingFeed(page, size)
        );
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Feed Service is Running!");
    }
}