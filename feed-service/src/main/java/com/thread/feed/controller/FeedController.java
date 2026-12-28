package com.thread.feed.controller;

import com.thread.feed.dto.FeedPostsResponse;
import com.thread.feed.dto.FollowingUsersResponse;
import com.thread.feed.dto.ForYouUsersResponse;
import com.thread.feed.service.FeedService;

import jakarta.validation.constraints.Min;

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
    public ResponseEntity<FeedPostsResponse> getFollowingFeed(
            @RequestParam @Min(1) Long userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        return ResponseEntity.ok(feedService.getFollowingPostsFeed(userId, page, size));
    }

    @GetMapping("/for-you")
    public ResponseEntity<FeedPostsResponse> getForYouFeed(
            @RequestParam @Min(1) Long userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        return ResponseEntity.ok(feedService.getForYouPostsFeed(userId, page, size));
    }

    @GetMapping("/recent")
    public ResponseEntity<FeedPostsResponse> getRecentFeed(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        return ResponseEntity.ok(feedService.getRecentPostsFeed(page, size));
    }

    @GetMapping("/following/users")
    public ResponseEntity<FollowingUsersResponse> getFollowingUsers(
            @RequestParam @Min(1) Long userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        return ResponseEntity.ok(feedService.getFollowingUsersFeed(userId, page, size));
    }

    @GetMapping("/for-you/users")
    public ResponseEntity<ForYouUsersResponse> getForYouUsers(
            @RequestParam @Min(1) Long userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        return ResponseEntity.ok(feedService.getForYouUsersFeed(userId, page, size));
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Feed Service is Running!");
    }
}
