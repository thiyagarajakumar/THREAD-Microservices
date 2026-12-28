
package com.thread.postservice.service;

import com.thread.postservice.dto.PostRequestDTO;
import com.thread.postservice.dto.PostResponseDTO;
import com.thread.postservice.entity.Post;
import com.thread.postservice.exception.PostNotFoundException;
import com.thread.postservice.repository.PostRepository;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.io.IOException;
import java.util.Map;

@Service
public class PostService {

    private static final String POST_EVENTS_TOPIC = "post-events-clean";

    private final PostRepository postRepository;
    private final Cloudinary cloudinary;

    @Autowired(required = false)
    private KafkaTemplate<String, String> kafkaTemplate;

    public PostService(PostRepository postRepository,
                       Cloudinary cloudinary) {

        this.postRepository = postRepository;
        this.cloudinary = cloudinary;
    }

    private void publishPostEvent(String eventType, Post post) {
        if (kafkaTemplate == null || post == null) {
            return;
        }
        try {
            String content = post.getContent() == null ? "" : post.getContent();
            String escapedContent = content
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
            String postType = (post.getImageUrl() != null && !post.getImageUrl().isBlank())
                    ? "IMAGE" : "TEXT";
            String payload = String.format(
                    "{\"eventType\":\"%s\",\"postId\":%d,\"title\":\"\",\"content\":\"%s\",\"postType\":\"%s\"}",
                    eventType,
                    post.getId() == null ? 0L : post.getId(),
                    escapedContent,
                    postType
            );
            kafkaTemplate.send(POST_EVENTS_TOPIC, String.valueOf(post.getId()), payload);
        } catch (Exception ex) {
            System.err.println("Failed to publish Kafka post event (" + eventType + "): " + ex.getMessage());
        }
    }

    // Convert Entity to Response DTO
    public PostResponseDTO convertToDTO(Post post) {

        PostResponseDTO dto = new PostResponseDTO();

        dto.setId(post.getId());
        dto.setAuthorId(post.getAuthorId());
        dto.setContent(post.getContent());
        dto.setImageUrl(post.getImageUrl());
        dto.setCreatedAt(post.getCreatedAt());

        return dto;
    }

    // 1. Create Post
    public Post createPost(PostRequestDTO postDTO) {

        Post post = new Post();

        post.setAuthorId(postDTO.getAuthorId());
        post.setContent(postDTO.getContent());
        post.setImageUrl(postDTO.getImageUrl());

        Post saved = postRepository.save(post);
        publishPostEvent("POST_CREATED", saved);
        return saved;
    }

    // 2. Get All Posts with Pagination and Sorting
    public Page<PostResponseDTO> getAllPosts(int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );

        return postRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    // 3. Get Single Post
    public Post getPostById(Long id) {

        return postRepository.findById(id)
                .orElseThrow(() ->
                        new PostNotFoundException("Post not found"));
    }

    // 4. Update Post
    public Post updatePost(Long id, PostRequestDTO updatedDTO) {

        Post existingPost = getPostById(id);

        existingPost.setContent(updatedDTO.getContent());

        Post updated = postRepository.save(existingPost);
        publishPostEvent("POST_UPDATED", updated);
        return updated;
    }

    // 5. Delete Post
    public void deletePost(Long id) throws IOException {

        Post post = getPostById(id);

        if (post.getImagePublicId() != null &&
                !post.getImagePublicId().isBlank()) {

            cloudinary.uploader().destroy(
                    post.getImagePublicId(),
                    ObjectUtils.emptyMap()
            );
        }

        postRepository.delete(post);
        publishPostEvent("POST_DELETED", post);
    }

    // 6. Get Posts By User with Pagination and Sorting
    public Page<PostResponseDTO> getPostsByUser(
            Long userId, int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );

        return postRepository.findByAuthorId(userId, pageable)
                .map(this::convertToDTO);
    }

    // 7. Upload or Replace Post Image
    public Post uploadImage(Long id, MultipartFile image)
            throws IOException {

        Post post = getPostById(id);

        // Validate empty file
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException(
                    "Image cannot be empty");
        }

        // Validate image type
        if (image.getContentType() == null ||
                !image.getContentType().startsWith("image/")) {

            throw new IllegalArgumentException(
                    "Only image files are allowed");
        }

        // Validate image size (5 MB)
        long maxSize = 5 * 1024 * 1024;

        if (image.getSize() > maxSize) {
            throw new IllegalArgumentException(
                    "Image size must not exceed 5 MB");
        }

        // Upload image to Cloudinary
        Map<String, Object> uploadResult =
                cloudinary.uploader().upload(
                        image.getBytes(),
                        ObjectUtils.asMap(
                                "folder", "thread/posts"
                        )
                );

        // Get image URL and Public ID
        String newImageUrl =
                uploadResult.get("secure_url").toString();

        String newImagePublicId =
                uploadResult.get("public_id").toString();

        // Store old image Public ID
        String oldImagePublicId = post.getImagePublicId();

        // Update post image details
        post.setImageUrl(newImageUrl);
        post.setImagePublicId(newImagePublicId);

        Post savedPost = postRepository.save(post);

        // Delete old image after successful database save
        if (oldImagePublicId != null &&
                !oldImagePublicId.isBlank()) {

            try {
                cloudinary.uploader().destroy(
                        oldImagePublicId,
                        ObjectUtils.emptyMap()
                );

            } catch (Exception exception) {

                System.err.println(
                        "Failed to delete old Cloudinary image: "
                                + oldImagePublicId
                );
            }
        }

        return savedPost;
    }

    // 8. Search Posts with Pagination and Sorting
    public Page<PostResponseDTO> searchPosts(
            String keyword, int page, int size) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );

        return postRepository
                .findByContentContainingIgnoreCase(
                        keyword.trim(), pageable)
                .map(this::convertToDTO);
    }
}
