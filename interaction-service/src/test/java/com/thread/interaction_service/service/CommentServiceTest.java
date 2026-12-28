
package com.thread.interaction_service.service;

import com.thread.interaction_service.dto.CommentRequestDTO;
import com.thread.interaction_service.dto.CommentResponseDTO;
import com.thread.interaction_service.entity.Comment;
import com.thread.interaction_service.repository.CommentRepository;
import com.thread.interaction_service.grpc.PostGrpcClient;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostGrpcClient postGrpcClient;

    @InjectMocks
    private CommentService commentService;

    private CommentRequestDTO request;

    @BeforeEach
    void setUp() {

        request = new CommentRequestDTO();
        request.setUserId(101L);
        request.setPostId(3L);
        request.setParentCommentId(null);
        request.setContent("Nice post!");

        // Simulate Post Service confirming that post 3 exists
      lenient().when(postGrpcClient.checkPostExists(3L)).thenReturn(true);
    }

    // 1. Successfully create a normal comment
    @Test
    void testCreateCommentSuccessfully() {

        Comment comment = createComment(
                1L, 101L, 3L, null, "Nice post!");

        when(commentRepository.save(any(Comment.class)))
                .thenReturn(comment);

        CommentResponseDTO response =
                commentService.createComment(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(101L, response.getUserId());
        assertEquals(3L, response.getPostId());
        assertEquals("Nice post!", response.getContent());

        verify(postGrpcClient).checkPostExists(3L);
        verify(commentRepository).save(any(Comment.class));
    }

    // 2. Successfully create a reply
    @Test
    void testCreateReplySuccessfully() {

        request.setParentCommentId(10L);

        Comment parent = createComment(
                10L, 201L, 3L, null, "Original comment");

        Comment reply = createComment(
                11L, 101L, 3L, 10L, "Thank you!");

        when(commentRepository.findById(10L))
                .thenReturn(Optional.of(parent));

        when(commentRepository.save(any(Comment.class)))
                .thenReturn(reply);

        CommentResponseDTO response =
                commentService.createComment(request);

        assertNotNull(response);
        assertEquals(11L, response.getId());
        assertEquals(10L, response.getParentCommentId());
        assertEquals("Thank you!", response.getContent());

        verify(commentRepository).save(any(Comment.class));
    }

    // 3. Reject reply when parent comment does not exist
    @Test
    void testCreateReplyWithInvalidParent() {

        request.setParentCommentId(99L);

        when(commentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.createComment(request)
        );

        verify(commentRepository, never()).save(any(Comment.class));
    }

    // 4. Reject reply when parent belongs to another post
    @Test
    void testCreateReplyForDifferentPost() {

        request.setParentCommentId(10L);

        Comment parent = createComment(
                10L, 201L, 5L, null, "Original comment");

        when(commentRepository.findById(10L))
                .thenReturn(Optional.of(parent));

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.createComment(request)
        );

        verify(commentRepository, never()).save(any(Comment.class));
    }

    // 5. Reject replies to replies
    @Test
    void testReplyToReplyNotAllowed() {

        request.setParentCommentId(10L);

        Comment parentReply = createComment(
                10L, 201L, 3L, 5L, "Existing reply");

        when(commentRepository.findById(10L))
                .thenReturn(Optional.of(parentReply));

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.createComment(request)
        );

        verify(commentRepository, never()).save(any(Comment.class));
    }

    // 6. Get comments by post
    @Test
    void testGetCommentsByPost() {

        Comment comment1 = createComment(
                1L, 101L, 3L, null, "Nice post!");

        Comment comment2 = createComment(
                2L, 102L, 3L, null, "Great work!");

        when(commentRepository
                .findByPostIdAndParentCommentIdIsNullOrderByCreatedAtAsc(3L))
                .thenReturn(List.of(comment1, comment2));

        List<CommentResponseDTO> responses =
                commentService.getCommentsByPost(3L);

        assertEquals(2, responses.size());
        assertEquals("Nice post!", responses.get(0).getContent());

        verify(commentRepository)
                .findByPostIdAndParentCommentIdIsNullOrderByCreatedAtAsc(3L);
    }

    // 7. Get replies
    @Test
    void testGetReplies() {

        Comment reply1 = createComment(
                2L, 102L, 3L, 1L, "Thank you!");

        Comment reply2 = createComment(
                3L, 103L, 3L, 1L, "Agreed!");

        when(commentRepository.existsById(1L))
                .thenReturn(true);

        when(commentRepository
                .findByParentCommentIdOrderByCreatedAtAsc(1L))
                .thenReturn(List.of(reply1, reply2));

        List<CommentResponseDTO> responses =
                commentService.getReplies(1L);

        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).getParentCommentId());

        verify(commentRepository).existsById(1L);
    }

    // 8. Reject get replies for missing comment
    @Test
    void testGetRepliesForInvalidComment() {

        when(commentRepository.existsById(99L))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.getReplies(99L)
        );
    }

    // 9. Successfully update a comment
    @Test
    void testUpdateCommentSuccessfully() {

        Comment comment = createComment(
                1L, 101L, 3L, null, "Old comment");

        when(commentRepository.findById(1L))
                .thenReturn(Optional.of(comment));

        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CommentResponseDTO response =
                commentService.updateComment(
                        1L, 101L, "Updated comment");

        assertEquals("Updated comment", response.getContent());

        verify(commentRepository).save(comment);
    }

    // 10. Reject update by another user
    @Test
    void testUpdateCommentByAnotherUser() {

        Comment comment = createComment(
                1L, 101L, 3L, null, "Old comment");

        when(commentRepository.findById(1L))
                .thenReturn(Optional.of(comment));

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.updateComment(
                        1L, 202L, "Updated comment")
        );

        verify(commentRepository, never()).save(any(Comment.class));
    }

    // 11. Reject update for empty content
    @Test
    void testUpdateCommentWithEmptyContent() {

        Comment comment = createComment(
                1L, 101L, 3L, null, "Old comment");

        when(commentRepository.findById(1L))
                .thenReturn(Optional.of(comment));

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.updateComment(
                        1L, 101L, "  ")
        );

        verify(commentRepository, never()).save(any(Comment.class));
    }

    // 12. Successfully delete comment and replies
    @Test
    void testDeleteCommentSuccessfully() {

        Comment comment = createComment(
                1L, 101L, 3L, null, "Parent comment");

        Comment reply = createComment(
                2L, 102L, 3L, 1L, "Reply");

        when(commentRepository.findById(1L))
                .thenReturn(Optional.of(comment));

        when(commentRepository
                .findByParentCommentIdOrderByCreatedAtAsc(1L))
                .thenReturn(List.of(reply));

        assertDoesNotThrow(
                () -> commentService.deleteComment(1L, 101L));

        verify(commentRepository).deleteAll(List.of(reply));
        verify(commentRepository).delete(comment);
    }

    // 13. Reject deletion by another user
    @Test
    void testDeleteCommentByAnotherUser() {

        Comment comment = createComment(
                1L, 101L, 3L, null, "Parent comment");

        when(commentRepository.findById(1L))
                .thenReturn(Optional.of(comment));

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.deleteComment(1L, 202L)
        );

        verify(commentRepository, never()).delete(any(Comment.class));
    }

    // 14. Get comments by user
    @Test
    void testGetCommentsByUser() {

        Comment comment1 = createComment(
                1L, 101L, 3L, null, "Nice post!");

        Comment comment2 = createComment(
                2L, 101L, 4L, null, "Great work!");

        when(commentRepository.findByUserIdOrderByCreatedAtDesc(101L))
                .thenReturn(List.of(comment1, comment2));

        List<CommentResponseDTO> responses =
                commentService.getCommentsByUser(101L);

        assertEquals(2, responses.size());

        verify(commentRepository)
                .findByUserIdOrderByCreatedAtDesc(101L);
    }

    // 15. Get comment count
    @Test
    void testGetCommentCount() {

        when(commentRepository.countByPostId(3L))
                .thenReturn(25L);

        long count = commentService.getCommentCount(3L);

        assertEquals(25L, count);

        verify(commentRepository).countByPostId(3L);
    }

    // Helper method to create Comment objects
    private Comment createComment(
            Long id,
            Long userId,
            Long postId,
            Long parentCommentId,
            String content) {

        Comment comment = new Comment();

        comment.setId(id);
        comment.setUserId(userId);
        comment.setPostId(postId);
        comment.setParentCommentId(parentCommentId);
        comment.setContent(content);
        comment.setCreatedAt(LocalDateTime.now());

        return comment;
    }
}
