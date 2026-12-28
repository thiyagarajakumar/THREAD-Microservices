
package com.thread.interaction_service.controller;

import com.thread.interaction_service.dto.LikeRequestDTO;
import com.thread.interaction_service.dto.LikeResponseDTO;
import com.thread.interaction_service.service.LikeService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/interactions/likes")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping
    public ResponseEntity<LikeResponseDTO> likePost(
            @Valid @RequestBody LikeRequestDTO request) {

        LikeResponseDTO response = likeService.likePost(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @DeleteMapping
    public ResponseEntity<String> unlikePost(
            @RequestParam @Positive Long userId,
            @RequestParam @Positive Long postId) {

        likeService.unlikePost(userId, postId);

        return ResponseEntity.ok("Post unliked successfully");
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> checkLike(
            @RequestParam @Positive Long userId,
            @RequestParam @Positive Long postId) {

        return ResponseEntity.ok(
                likeService.checkLike(userId, postId)
        );
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<LikeResponseDTO>> getLikesByPost(
            @PathVariable @Positive Long postId) {

        return ResponseEntity.ok(
                likeService.getLikesByPost(postId)
        );
    }

    @GetMapping("/post/{postId}/count")
    public ResponseEntity<Long> getLikeCount(
            @PathVariable @Positive Long postId) {

        return ResponseEntity.ok(
                likeService.getLikeCount(postId)
        );
    }
}
