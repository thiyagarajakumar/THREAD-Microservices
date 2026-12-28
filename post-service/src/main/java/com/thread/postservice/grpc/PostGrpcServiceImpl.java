
package com.thread.postservice.grpc;

import com.thread.postservice.repository.PostRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

@Service
public class PostGrpcServiceImpl
        extends PostServiceGrpcGrpc.PostServiceGrpcImplBase {

    private final PostRepository postRepository;

    public PostGrpcServiceImpl(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // Check whether post exists
    @Override
    public void checkPostExists(
            CheckPostRequest request,
            StreamObserver<CheckPostResponse> responseObserver) {

        long postId = request.getPostId();

        boolean exists = postRepository.existsById(postId);

        CheckPostResponse response = CheckPostResponse.newBuilder()
                .setExists(exists)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // Get post details
    @Override
    public void getPostById(
            GetPostRequest request,
            StreamObserver<GetPostResponse> responseObserver) {

        long postId = request.getPostId();

        postRepository.findById(postId).ifPresentOrElse(post -> {

            GetPostResponse response = GetPostResponse.newBuilder()
                    .setId(post.getId() == null ? 0L : post.getId())
                    .setAuthorId(post.getAuthorId() == null ? 0L : post.getAuthorId())
                    .setContent(post.getContent() == null ? "" : post.getContent())
                    .setImageUrl(post.getImageUrl() == null ? "" : post.getImageUrl())
                    .setCreatedAt(post.getCreatedAt() == null
                            ? ""
                            : post.getCreatedAt().toString())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        }, () -> responseObserver.onError(
                io.grpc.Status.NOT_FOUND
                        .withDescription("Post not found: " + postId)
                        .asRuntimeException()
        ));
    }
}
