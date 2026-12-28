
package com.thread.postservice.controller;

import java.io.IOException;

import com.thread.postservice.dto.PostRequestDTO;
import com.thread.postservice.dto.PostResponseDTO;
import com.thread.postservice.entity.Post;
import com.thread.postservice.service.PostService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // 1. Create Post
    @PostMapping
    public PostResponseDTO createPost(
            @Valid @RequestBody PostRequestDTO postDTO) {

        Post savedPost = postService.createPost(postDTO);

        return postService.convertToDTO(savedPost);
    }

    // 2. Get All Posts with Pagination and Validation
    @GetMapping
    public Page<PostResponseDTO> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        validatePagination(page, size);

        return postService.getAllPosts(page, size);
    }

    // 3. Get Single Post
    @GetMapping("/{id}")
    public PostResponseDTO getPostById(@PathVariable Long id) {

        Post post = postService.getPostById(id);

        return postService.convertToDTO(post);
    }

    // 4. Update Post
    @PutMapping("/{id}")
    public PostResponseDTO updatePost(
            @PathVariable Long id,
            @Valid @RequestBody PostRequestDTO postDTO) {

        Post updatedPost = postService.updatePost(id, postDTO);

        return postService.convertToDTO(updatedPost);
    }

    // 5. Delete Post
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePost(@PathVariable Long id)
            throws IOException {

        postService.deletePost(id);

        return ResponseEntity.ok("Post deleted successfully");
    }

    // 6. Get Posts By User with Pagination and Validation
    @GetMapping("/user/{userId}")
    public Page<PostResponseDTO> getPostsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        validatePagination(page, size);

        return postService.getPostsByUser(userId, page, size);
    }

    // 7. Upload Post Image
    @PostMapping("/{id}/image")
    public PostResponseDTO uploadImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image)
            throws IOException {

        Post updatedPost = postService.uploadImage(id, image);

        return postService.convertToDTO(updatedPost);
    }

    // 8. Search Posts with Pagination
    @GetMapping("/search")
    public Page<PostResponseDTO> searchPosts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        validatePagination(page, size);

        return postService.searchPosts(keyword, page, size);
    }

    // Pagination Validation
    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }
    }
}
