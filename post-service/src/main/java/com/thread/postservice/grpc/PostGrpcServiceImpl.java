
package com.thread.postservice.grpc;

import com.thread.postservice.entity.Post;
import com.thread.postservice.repository.PostRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostGrpcServiceImpl
        extends PostServiceGrpcGrpc.PostServiceGrpcImplBase {

    private final PostRepository postRepository;

    public PostGrpcServiceImpl(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    private GetPostResponse toProto(Post post) {
        return GetPostResponse.newBuilder()
                .setId(post.getId() == null ? 0L : post.getId())
                .setAuthorId(post.getAuthorId() == null ? 0L : post.getAuthorId())
                .setContent(post.getContent() == null ? "" : post.getContent())
                .setImageUrl(post.getImageUrl() == null ? "" : post.getImageUrl())
                .setCreatedAt(post.getCreatedAt() == null ? "" : post.getCreatedAt().toString())
                .build();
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

    @Override
    public void getPostsByAuthorIds(
            GetPostsByAuthorIdsRequest request,
            StreamObserver<GetPostsResponse> responseObserver) {

        List<Long> authorIds = request.getAuthorIdsList();
        int page = Math.max(0, request.getPage());
        int size = request.getSize() <= 0 ? 10 : request.getSize();

        if (authorIds.isEmpty()) {
            responseObserver.onNext(GetPostsResponse.newBuilder()
                    .setTotalElements(0)
                    .setTotalPages(0)
                    .build());
            responseObserver.onCompleted();
            return;
        }

        Page<Post> postPage = postRepository.findByAuthorIdIn(
                authorIds,
                PageRequest.of(page, size, Sort.by("createdAt").descending())
        );

        GetPostsResponse.Builder builder = GetPostsResponse.newBuilder()
                .setTotalElements(postPage.getTotalElements())
                .setTotalPages(postPage.getTotalPages());
        postPage.getContent().forEach(post -> builder.addPosts(toProto(post)));

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void getRecentPosts(
            GetRecentPostsRequest request,
            StreamObserver<GetPostsResponse> responseObserver) {

        int page = Math.max(0, request.getPage());
        int size = request.getSize() <= 0 ? 10 : request.getSize();

        Page<Post> postPage = postRepository.findAll(
                PageRequest.of(page, size, Sort.by("createdAt").descending())
        );

        GetPostsResponse.Builder builder = GetPostsResponse.newBuilder()
                .setTotalElements(postPage.getTotalElements())
                .setTotalPages(postPage.getTotalPages());
        postPage.getContent().forEach(post -> builder.addPosts(toProto(post)));

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }
}
