package com.thread.follow.controller;

import com.thread.follow.entity.Follow;
import com.thread.follow.service.FollowService;

import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/follows")
@Validated
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    // Temporary testing user
    private Long getCurrentUserId() {
        return 101L;
    }

    // 1. Follow User
    @PostMapping("/{userId}")
    public ResponseEntity<Follow> followUser(
            @PathVariable @Positive Long userId) {

        Follow follow = followService.followUser(
                getCurrentUserId(), userId
        );

        return ResponseEntity.ok(follow);
    }

    // 2. Unfollow User
    @DeleteMapping("/{userId}")
    public ResponseEntity<String> unfollowUser(
            @PathVariable @Positive Long userId) {

        followService.unfollowUser(
                getCurrentUserId(), userId
        );

        return ResponseEntity.ok("Unfollowed successfully");
    }

    // 3. Get Followers List
    @GetMapping("/{userId}/followers")
    public ResponseEntity<List<Follow>> getFollowers(
            @PathVariable @Positive Long userId) {

        return ResponseEntity.ok(
                followService.getFollowers(userId)
        );
    }

    // 4. Get Following List
    @GetMapping("/{userId}/following")
    public ResponseEntity<List<Follow>> getFollowing(
            @PathVariable @Positive Long userId) {

        return ResponseEntity.ok(
                followService.getFollowing(userId)
        );
    }

    // 5. Get Following Count
    @GetMapping("/{userId}/following/count")
    public ResponseEntity<Long> getFollowingCount(
            @PathVariable @Positive Long userId) {

        return ResponseEntity.ok(
                followService.getFollowingCount(userId)
        );
    }

    // 6. Get Followers Count
    @GetMapping("/{userId}/followers/count")
    public ResponseEntity<Long> getFollowersCount(
            @PathVariable @Positive Long userId) {

        return ResponseEntity.ok(
                followService.getFollowersCount(userId)
        );
    }

    // 7. Get Mutual Connections
    @GetMapping("/{profileUserId}/mutual")
    public ResponseEntity<List<Long>> getMutualConnections(
            @PathVariable @Positive Long profileUserId) {

        return ResponseEntity.ok(
                followService.getMutualFollowers(
                        getCurrentUserId(),
                        profileUserId
                )
        );
    }

    // 8. Get Follow Suggestions
    @GetMapping("/suggestions")
    public ResponseEntity<List<Long>> getFollowSuggestions() {

        return ResponseEntity.ok(
                followService.getFollowSuggestions(
                        getCurrentUserId()
                )
        );
    }
}