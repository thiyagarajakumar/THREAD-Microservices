
package com.thread.searchservice.repository;

import com.thread.searchservice.entity.SearchDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SearchRepository extends JpaRepository<SearchDocument, Long> {

    // Find a post using its original post ID
    Optional<SearchDocument> findByPostId(Long postId);

    // Full-text keyword search with optional post type filter
    @Query(
            value = """
                    SELECT *
                    FROM search_documents
                    WHERE MATCH(title, content)
                    AGAINST(:keyword IN NATURAL LANGUAGE MODE)
                    AND (
                        :postType IS NULL
                        OR post_type = :postType
                    )
                    ORDER BY created_at DESC
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM search_documents
                    WHERE MATCH(title, content)
                    AGAINST(:keyword IN NATURAL LANGUAGE MODE)
                    AND (
                        :postType IS NULL
                        OR post_type = :postType
                    )
                    """,
            nativeQuery = true
    )
    Page<SearchDocument> searchPostsWithKeyword(
            @Param("keyword") String keyword,
            @Param("postType") String postType,
            Pageable pageable
    );

    // Search all posts with optional post type filter
    @Query(
            value = """
                    SELECT *
                    FROM search_documents
                    WHERE (:postType IS NULL OR post_type = :postType)
                    ORDER BY created_at DESC
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM search_documents
                    WHERE (:postType IS NULL OR post_type = :postType)
                    """,
            nativeQuery = true
    )
    Page<SearchDocument> searchPostsWithoutKeyword(
            @Param("postType") String postType,
            Pageable pageable
    );

    // Search suggestions based on post titles
    @Query("""
            SELECT DISTINCT s.title
            FROM SearchDocument s
            WHERE s.title LIKE CONCAT(:keyword, '%')
            ORDER BY s.title
            """)
    List<String> findSuggestions(
            @Param("keyword") String keyword
    );
}
