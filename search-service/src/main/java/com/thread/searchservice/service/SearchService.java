
package com.thread.searchservice.service;

import com.thread.searchservice.dto.PostEvent;
import com.thread.searchservice.entity.SearchDocument;
import com.thread.searchservice.repository.SearchRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SearchService {

    private final SearchRepository searchRepository;

    public SearchService(SearchRepository searchRepository) {
        this.searchRepository = searchRepository;
    }

    // Advanced post search with keyword, type and pagination
    public Page<SearchDocument> searchPosts(
            String keyword,
            String postType,
            int page,
            int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (postType != null && !postType.isBlank()) {
            String type = postType.trim().toUpperCase();

            if (!List.of("TEXT", "IMAGE", "VIDEO").contains(type)) {
                throw new IllegalArgumentException(
                        "Invalid post type. Use TEXT, IMAGE or VIDEO");
            }

            postType = type;
        } else {
            postType = null;
        }

        if (keyword != null && keyword.isBlank()) {
            keyword = null;
        }

        Pageable pageable = PageRequest.of(page, size);

       if (keyword == null || keyword.isBlank()) {
    return searchRepository.searchPostsWithoutKeyword(
            postType,
            pageable
    );
}

return searchRepository.searchPostsWithKeyword(
        keyword.trim(),
        postType,
        pageable
);
    }

    // Search suggestions
    public List<String> getSuggestions(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException(
                    "Suggestion keyword cannot be empty");
        }

        return searchRepository.findSuggestions(keyword.trim());
    }

    // Handle newly created posts
    @Transactional
    public void createPost(PostEvent event) {

        SearchDocument document = searchRepository
                .findByPostId(event.getPostId())
                .orElseGet(SearchDocument::new);

        document.setPostId(event.getPostId());
        document.setTitle(event.getTitle());
        document.setContent(event.getContent());
        document.setPostType(event.getPostType());

        searchRepository.save(document);

        System.out.println("Post indexed: " + event.getPostId());
    }

    // Handle updated posts
    @Transactional
    public void updatePost(PostEvent event) {

        SearchDocument document = searchRepository
                .findByPostId(event.getPostId())
                .orElseGet(SearchDocument::new);

        document.setPostId(event.getPostId());
        document.setTitle(event.getTitle());
        document.setContent(event.getContent());
        document.setPostType(event.getPostType());

        searchRepository.save(document);

        System.out.println("Post updated in search index: "
                + event.getPostId());
    }

    // Handle deleted posts
    @Transactional
    public void deletePost(Long postId) {

        searchRepository.findByPostId(postId)
                .ifPresent(searchRepository::delete);

        System.out.println("Post removed from search index: " + postId);
    }
}
