package com.thread.postservice.repository;

import com.thread.postservice.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByAuthorId(Long authorId, Pageable pageable);

    Page<Post> findByAuthorIdIn(List<Long> authorIds, Pageable pageable);

    Page<Post> findByContentContainingIgnoreCase(
            String keyword,
            Pageable pageable
    );
}