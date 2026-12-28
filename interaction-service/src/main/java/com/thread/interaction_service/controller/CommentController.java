
package com.thread.interaction_service.controller;

import com.thread.interaction_service.dto.CommentRequestDTO;
import com.thread.interaction_service.dto.CommentResponseDTO;
import com.thread.interaction_service.dto.CommentUpdateRequestDTO;
import com.thread.interaction_service.service.CommentService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/interactions/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<CommentResponseDTO> createComment(
            @Valid @RequestBody CommentRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.createComment(request));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<CommentResponseDTO>> getCommentsByPost(
            @PathVariable @Positive Long postId) {

        return ResponseEntity.ok(commentService.getCommentsByPost(postId));
    }

    @GetMapping("/{commentId}/replies")
    public ResponseEntity<List<CommentResponseDTO>> getReplies(
            @PathVariable @Positive Long commentId) {

        return ResponseEntity.ok(commentService.getReplies(commentId));
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponseDTO> updateComment(
            @PathVariable @Positive Long commentId,
            @RequestParam @Positive Long userId,
            @Valid @RequestBody CommentUpdateRequestDTO request) {

        return ResponseEntity.ok(
                commentService.updateComment(
                        commentId,
                        userId,
                        request.getContent()
                )
        );
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<String> deleteComment(
            @PathVariable @Positive Long commentId,
            @RequestParam @Positive Long userId) {

        commentService.deleteComment(commentId, userId);

        return ResponseEntity.ok("Comment deleted successfully");
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CommentResponseDTO>> getCommentsByUser(
            @PathVariable @Positive Long userId) {

        return ResponseEntity.ok(commentService.getCommentsByUser(userId));
    }

    @GetMapping("/post/{postId}/count")
    public ResponseEntity<Long> getCommentCount(
            @PathVariable @Positive Long postId) {

        return ResponseEntity.ok(commentService.getCommentCount(postId));
    }
}
