
package com.thread.interaction_service.controller;

import com.thread.interaction_service.grpc.PostGrpcClient;
import com.thread.postservice.grpc.GetPostResponse;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/grpc-test")
public class PostGrpcTestController {

    private final PostGrpcClient postGrpcClient;

    public PostGrpcTestController(PostGrpcClient postGrpcClient) {
        this.postGrpcClient = postGrpcClient;
    }

    @GetMapping("/post/{postId}/exists")
    public boolean checkPostExists(@PathVariable Long postId) {
        return postGrpcClient.checkPostExists(postId);
    }

    @GetMapping("/post/{postId}")
    public Map<String, Object> getPostById(
            @PathVariable Long postId) {

        GetPostResponse post =
                postGrpcClient.getPostById(postId);

        Map<String, Object> response = new HashMap<>();

        response.put("id", post.getId());
        response.put("authorId", post.getAuthorId());
        response.put("content", post.getContent());
        response.put("imageUrl", post.getImageUrl());
        response.put("createdAt", post.getCreatedAt());

        return response;
    }
}
