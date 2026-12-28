
package com.thread.interaction_service.grpc;

import com.thread.postservice.grpc.CheckPostRequest;
import com.thread.postservice.grpc.CheckPostResponse;
import com.thread.postservice.grpc.GetPostRequest;
import com.thread.postservice.grpc.GetPostResponse;
import com.thread.postservice.grpc.PostServiceGrpcGrpc;

import org.springframework.stereotype.Component;

@Component
public class PostGrpcClient {

    private final PostServiceGrpcGrpc.PostServiceGrpcBlockingStub postServiceStub;

    public PostGrpcClient(
            PostServiceGrpcGrpc.PostServiceGrpcBlockingStub postServiceStub) {

        this.postServiceStub = postServiceStub;
    }

    // Check whether a post exists
    public boolean checkPostExists(Long postId) {

        CheckPostRequest request = CheckPostRequest.newBuilder()
                .setPostId(postId)
                .build();

        CheckPostResponse response =
                postServiceStub.checkPostExists(request);

        return response.getExists();
    }

    // Get complete post details
    public GetPostResponse getPostById(Long postId) {

        GetPostRequest request = GetPostRequest.newBuilder()
                .setPostId(postId)
                .build();

        return postServiceStub.getPostById(request);
    }
}
