
package com.thread.interaction_service.service;

import com.thread.interaction_service.dto.CommentRequestDTO;
import com.thread.interaction_service.dto.CommentResponseDTO;
import com.thread.interaction_service.entity.Comment;
import com.thread.interaction_service.repository.CommentRepository;
import com.thread.interaction_service.grpc.PostGrpcClient;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostGrpcClient postGrpcClient;

    public CommentService(
            CommentRepository commentRepository,
            PostGrpcClient postGrpcClient) {

        this.commentRepository = commentRepository;
        this.postGrpcClient = postGrpcClient;
    }

    // Create a normal comment or reply
    @Transactional
    public CommentResponseDTO createComment(CommentRequestDTO request) {

        // Step 1: Validate request
        if (request == null) {
            throw new IllegalArgumentException(
                    "Comment request cannot be null");
        }

        if (request.getUserId() == null || request.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        if (request.getPostId() == null || request.getPostId() <= 0) {
            throw new IllegalArgumentException("Invalid post ID");
        }

        if (request.getContent() == null ||
                request.getContent().isBlank()) {

            throw new IllegalArgumentException(
                    "Comment content cannot be empty");
        }

        if (request.getContent().length() > 2000) {
            throw new IllegalArgumentException(
                    "Comment cannot exceed 2000 characters");
        }

        // Step 2: Verify post exists through gRPC
        boolean postExists =
                postGrpcClient.checkPostExists(request.getPostId());

        if (!postExists) {
            throw new IllegalArgumentException(
                    "Post does not exist: " + request.getPostId());
        }

        // Step 3: Validate parent comment (if this is a reply)
        if (request.getParentCommentId() != null) {

            if (request.getParentCommentId() <= 0) {
                throw new IllegalArgumentException(
                        "Invalid parent comment ID");
            }

            Comment parent = commentRepository
                    .findById(request.getParentCommentId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Parent comment not found"));

            if (!parent.getPostId().equals(request.getPostId())) {
                throw new IllegalArgumentException(
                        "Parent comment belongs to another post");
            }

            if (parent.getParentCommentId() != null) {
                throw new IllegalArgumentException(
                        "Replies to replies are not allowed");
            }
        }

        // Step 4: Create and save comment
        Comment comment = new Comment();

        comment.setUserId(request.getUserId());
        comment.setPostId(request.getPostId());
        comment.setParentCommentId(request.getParentCommentId());
        comment.setContent(request.getContent().trim());

        Comment savedComment = commentRepository.save(comment);

        return convertToDTO(savedComment);
    }

    // Get normal comments for a post
    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getCommentsByPost(Long postId) {

        validateId(postId, "post");

        return commentRepository
                .findByPostIdAndParentCommentIdIsNullOrderByCreatedAtAsc(postId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get replies for a comment
    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getReplies(Long commentId) {

        validateId(commentId, "comment");

        if (!commentRepository.existsById(commentId)) {
            throw new IllegalArgumentException("Comment not found");
        }

        return commentRepository
                .findByParentCommentIdOrderByCreatedAtAsc(commentId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Update a comment
    @Transactional
    public CommentResponseDTO updateComment(
            Long commentId,
            Long userId,
            String content) {

        validateId(commentId, "comment");
        validateId(userId, "user");

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Comment not found"));

        if (!comment.getUserId().equals(userId)) {
            throw new IllegalArgumentException(
                    "You can only update your own comments");
        }

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "Comment content cannot be empty");
        }

        if (content.length() > 2000) {
            throw new IllegalArgumentException(
                    "Comment cannot exceed 2000 characters");
        }

        comment.setContent(content.trim());

        Comment updatedComment = commentRepository.save(comment);

        return convertToDTO(updatedComment);
    }

    // Delete a comment and its replies
    @Transactional
    public void deleteComment(Long commentId, Long userId) {

        validateId(commentId, "comment");
        validateId(userId, "user");

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Comment not found"));

        if (!comment.getUserId().equals(userId)) {
            throw new IllegalArgumentException(
                    "You can only delete your own comments");
        }

        List<Comment> replies =
                commentRepository.findByParentCommentIdOrderByCreatedAtAsc(
                        commentId);

        commentRepository.deleteAll(replies);
        commentRepository.delete(comment);
    }

    // Get comments written by a user
    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getCommentsByUser(Long userId) {

        validateId(userId, "user");

        return commentRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Count comments on a post, including replies
    @Transactional(readOnly = true)
    public long getCommentCount(Long postId) {

        validateId(postId, "post");

        return commentRepository.countByPostId(postId);
    }

    // Validate IDs
    private void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Invalid " + fieldName + " ID");
        }
    }

    // Convert Entity into Response DTO
    private CommentResponseDTO convertToDTO(Comment comment) {

        return new CommentResponseDTO(
                comment.getId(),
                comment.getUserId(),
                comment.getPostId(),
                comment.getParentCommentId(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}
