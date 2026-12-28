
package com.thread.postservice;

import com.thread.postservice.dto.PostRequestDTO;
import com.thread.postservice.dto.PostResponseDTO;
import com.thread.postservice.entity.Post;
import com.thread.postservice.repository.PostRepository;
import com.thread.postservice.service.PostService;

import com.cloudinary.Cloudinary;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class PostServiceApplicationTests {

    @Mock
    private PostRepository postRepository;

    @Mock
    private Cloudinary cloudinary;

    @InjectMocks
    private PostService postService;


    // 1. Test Create Post
    @Test
    void testCreatePost() {

        PostRequestDTO dto = new PostRequestDTO();
        dto.setAuthorId(1L);
        dto.setContent("Hello THREAD");

        when(postRepository.save(any(Post.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.createPost(dto);

        assertEquals("Hello THREAD", result.getContent());
        assertEquals(1L, result.getAuthorId());

        verify(postRepository).save(any(Post.class));
    }


    // 2. Test Get All Posts
   @Test
void testGetAllPosts() {

    Post post1 = new Post();
    post1.setId(1L);
    post1.setContent("First Post");

    Post post2 = new Post();
    post2.setId(2L);
    post2.setContent("Second Post");

    Page<Post> posts = new PageImpl<>(
            List.of(post1, post2)
    );

    when(postRepository.findAll(any(Pageable.class)))
            .thenReturn(posts);

    Page<PostResponseDTO> result =
            postService.getAllPosts(0, 10);

    assertEquals(2, result.getContent().size());

    assertEquals(
            "First Post",
            result.getContent().get(0).getContent()
    );

    verify(postRepository).findAll(any(Pageable.class));
}


    // 3. Test Get Single Post
    @Test
    void testGetPostById() {

        Post post = new Post();
        post.setId(1L);
        post.setContent("Hello THREAD");

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        Post result = postService.getPostById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Hello THREAD", result.getContent());
    }


    // 4. Test Update Post
    @Test
    void testUpdatePost() {

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setContent("Old Content");

        PostRequestDTO updatedDTO = new PostRequestDTO();
        updatedDTO.setContent("New Content");

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(existingPost));

        when(postRepository.save(existingPost))
                .thenReturn(existingPost);

        Post result = postService.updatePost(1L, updatedDTO);

        assertEquals("New Content", result.getContent());
    }


    // 5. Test Delete Post
    @Test
    void testDeletePost() throws Exception{

        Post post = new Post();
        post.setId(1L);

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        postService.deletePost(1L);

        verify(postRepository).delete(post);
    }


    // 6. Test Get Posts By User
   @Test
void testGetPostsByUser() {

    Post post1 = new Post();
    post1.setId(1L);
    post1.setAuthorId(1L);

    Post post2 = new Post();
    post2.setId(2L);
    post2.setAuthorId(1L);

    Page<Post> posts = new PageImpl<>(
            List.of(post1, post2)
    );

    when(postRepository.findByAuthorId(
            eq(1L), any(Pageable.class)))
            .thenReturn(posts);

    Page<PostResponseDTO> result =
            postService.getPostsByUser(1L, 0, 10);

    assertEquals(2, result.getContent().size());

    assertEquals(
            1L,
            result.getContent().get(0).getAuthorId()
    );
}


    // 7. Test Empty Image Validation
    @Test
    void testUploadEmptyImage() throws Exception {

        Post post = new Post();
        post.setId(1L);

        MultipartFile image = mock(MultipartFile.class);

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        when(image.isEmpty()).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> postService.uploadImage(1L, image)
        );

        verify(postRepository, never()).save(any(Post.class));
    }
}
