
package com.thread.interaction_service.repository;

import com.thread.interaction_service.entity.Comment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // Get all normal comments for a post
    List<Comment> findByPostIdAndParentCommentIdIsNullOrderByCreatedAtAsc(
            Long postId
    );

    // Get all replies for a particular comment
    List<Comment> findByParentCommentIdOrderByCreatedAtAsc(
            Long parentCommentId
    );

    // Get comments written by a particular user
    List<Comment> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Count comments on a post
    long countByPostId(Long postId);
}
