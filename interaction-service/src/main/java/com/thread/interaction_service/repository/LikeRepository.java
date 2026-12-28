
package com.thread.interaction_service.repository;

import com.thread.interaction_service.entity.Like;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByUserIdAndPostId(
            Long userId,
            Long postId
    );

    boolean existsByUserIdAndPostId(
            Long userId,
            Long postId
    );

    long countByPostId(Long postId);

    List<Like> findByPostIdOrderByCreatedAtDesc(Long postId);

    long deleteByUserIdAndPostId(
            Long userId,
            Long postId
    );
}
