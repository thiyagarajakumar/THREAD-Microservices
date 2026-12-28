
package com.thread.interaction_service.service;

import com.thread.interaction_service.dto.LikeRequestDTO;
import com.thread.interaction_service.dto.LikeResponseDTO;
import com.thread.interaction_service.entity.Like;
import com.thread.interaction_service.grpc.PostGrpcClient;
import com.thread.interaction_service.repository.LikeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LikeServiceTest {

    @Mock
    private LikeRepository likeRepository;

    @Mock
    private PostGrpcClient postGrpcClient;

    @InjectMocks
    private LikeService likeService;

    private LikeRequestDTO request;

    @BeforeEach
    void setUp() {
        request = new LikeRequestDTO();
        request.setUserId(101L);
        request.setPostId(3L);

        lenient().when(postGrpcClient.checkPostExists(3L))
                .thenReturn(true);
    }

    @Test
    void testLikePostSuccess() {

        when(likeRepository.existsByUserIdAndPostId(101L, 3L))
                .thenReturn(false);

        when(likeRepository.saveAndFlush(any(Like.class)))
                .thenAnswer(invocation -> {
                    Like like = invocation.getArgument(0);
                    like.setId(1L);
                    ReflectionTestUtils.setField(
                            like, "createdAt", LocalDateTime.now()
                    );
                    return like;
                });

        LikeResponseDTO response = likeService.likePost(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(101L, response.getUserId());
        assertEquals(3L, response.getPostId());
        assertNotNull(response.getCreatedAt());

        verify(postGrpcClient).checkPostExists(3L);
        verify(likeRepository).saveAndFlush(any(Like.class));
    }

    @Test
    void testLikePostDuplicate() {

        when(likeRepository.existsByUserIdAndPostId(101L, 3L))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> likeService.likePost(request)
        );

        verify(likeRepository, never()).saveAndFlush(any(Like.class));
    }

    @Test
    void testLikePostNullRequest() {

        assertThrows(
                IllegalArgumentException.class,
                () -> likeService.likePost(null)
        );

        verifyNoInteractions(likeRepository);
    }

    @Test
    void testLikePostInvalidUserId() {

        request.setUserId(0L);

        assertThrows(
                IllegalArgumentException.class,
                () -> likeService.likePost(request)
        );

        verifyNoInteractions(likeRepository);
    }

    @Test
    void testLikePostInvalidPostId() {

        request.setPostId(-1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> likeService.likePost(request)
        );

        verifyNoInteractions(likeRepository);
    }

    @Test
    void testLikePostConcurrentDuplicate() {

        when(likeRepository.existsByUserIdAndPostId(101L, 3L))
                .thenReturn(false);

        when(likeRepository.saveAndFlush(any(Like.class)))
                .thenThrow(
                        new DataIntegrityViolationException("Duplicate")
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> likeService.likePost(request)
        );
    }

    @Test
    void testUnlikePostSuccess() {

        Like like = new Like();
        like.setId(1L);
        like.setUserId(101L);
        like.setPostId(3L);

        when(likeRepository.findByUserIdAndPostId(101L, 3L))
                .thenReturn(Optional.of(like));

        assertDoesNotThrow(
                () -> likeService.unlikePost(101L, 3L)
        );

        verify(likeRepository).delete(like);
    }

    @Test
    void testUnlikePostNotFound() {

        when(likeRepository.findByUserIdAndPostId(101L, 3L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> likeService.unlikePost(101L, 3L)
        );

        verify(likeRepository, never()).delete(any(Like.class));
    }

    @Test
    void testCheckLike() {

        when(likeRepository.existsByUserIdAndPostId(101L, 3L))
                .thenReturn(true);

        assertTrue(likeService.checkLike(101L, 3L));
    }

    @Test
    void testGetLikesByPost() {

        Like like1 = new Like();
        like1.setId(1L);
        like1.setUserId(101L);
        like1.setPostId(3L);

        Like like2 = new Like();
        like2.setId(2L);
        like2.setUserId(102L);
        like2.setPostId(3L);

        when(likeRepository.findByPostIdOrderByCreatedAtDesc(3L))
                .thenReturn(List.of(like1, like2));

        List<LikeResponseDTO> responses =
                likeService.getLikesByPost(3L);

        assertEquals(2, responses.size());
        assertEquals(101L, responses.get(0).getUserId());
        assertEquals(102L, responses.get(1).getUserId());
    }

    @Test
    void testGetLikeCount() {

        when(likeRepository.countByPostId(3L))
                .thenReturn(25L);

        assertEquals(25L, likeService.getLikeCount(3L));
    }
}
