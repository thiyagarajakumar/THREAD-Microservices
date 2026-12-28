
package com.thread.interaction_service.service;

import com.thread.interaction_service.dto.LikeRequestDTO;
import com.thread.interaction_service.dto.LikeResponseDTO;
import com.thread.interaction_service.entity.Like;
import com.thread.interaction_service.repository.LikeRepository;
import com.thread.interaction_service.grpc.PostGrpcClient;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LikeService {

    private final LikeRepository likeRepository;
    private final PostGrpcClient postGrpcClient;

    public LikeService(
            LikeRepository likeRepository,
            PostGrpcClient postGrpcClient) {

        this.likeRepository = likeRepository;
        this.postGrpcClient = postGrpcClient;
    }

    @Transactional
    public LikeResponseDTO likePost(LikeRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Like request cannot be null"
            );
        }

        if (request.getUserId() == null || request.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        if (request.getPostId() == null || request.getPostId() <= 0) {
            throw new IllegalArgumentException("Invalid post ID");
        }

        // Step 1: Verify post exists through gRPC
        boolean postExists =
                postGrpcClient.checkPostExists(request.getPostId());

        if (!postExists) {
            throw new IllegalArgumentException(
                    "Post does not exist: " + request.getPostId()
            );
        }

        // Step 2: Check duplicate like
        if (likeRepository.existsByUserIdAndPostId(
                request.getUserId(),
                request.getPostId())) {

            throw new IllegalArgumentException(
                    "User has already liked this post"
            );
        }

        // Step 3: Save like
        Like like = new Like();
        like.setUserId(request.getUserId());
        like.setPostId(request.getPostId());

        try {
            Like savedLike = likeRepository.saveAndFlush(like);
            return convertToDTO(savedLike);

        } catch (DataIntegrityViolationException exception) {
            throw new IllegalArgumentException(
                    "User has already liked this post"
            );
        }
    }

    @Transactional
    public void unlikePost(Long userId, Long postId) {

        validateIds(userId, postId);

        Like like = likeRepository
                .findByUserIdAndPostId(userId, postId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Like not found")
                );

        likeRepository.delete(like);
    }

    @Transactional(readOnly = true)
    public boolean checkLike(Long userId, Long postId) {

        validateIds(userId, postId);

        return likeRepository.existsByUserIdAndPostId(
                userId,
                postId
        );
    }

    @Transactional(readOnly = true)
    public List<LikeResponseDTO> getLikesByPost(Long postId) {

        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID");
        }

        return likeRepository
                .findByPostIdOrderByCreatedAtDesc(postId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getLikeCount(Long postId) {

        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID");
        }

        return likeRepository.countByPostId(postId);
    }

    private void validateIds(Long userId, Long postId) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID");
        }
    }

    private LikeResponseDTO convertToDTO(Like like) {

        return new LikeResponseDTO(
                like.getId(),
                like.getUserId(),
                like.getPostId(),
                like.getCreatedAt()
        );
    }
}
