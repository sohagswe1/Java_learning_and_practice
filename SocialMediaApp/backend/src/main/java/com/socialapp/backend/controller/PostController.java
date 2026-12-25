package com.socialapp.backend.controller;

import com.socialapp.backend.dto.CreatePostDTO;
import com.socialapp.backend.dto.FeedResponseDTO;
import com.socialapp.backend.dto.PostResponseDTO;
import com.socialapp.backend.dto.UpdatePostDTO;
import com.socialapp.backend.service.PostService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostResponseDTO> create(@Valid @RequestBody CreatePostDTO body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(body));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostResponseDTO> getOne(@PathVariable Long postId) {
        return ResponseEntity.ok(postService.getPostById(postId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<FeedResponseDTO> byAuthor(
        @PathVariable Long userId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(postService.getUserPosts(userId, page, size));
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostResponseDTO> update(
        @PathVariable Long postId,
        @Valid @RequestBody UpdatePostDTO body
    ) {
        return ResponseEntity.ok(postService.updatePost(postId, body));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Map<String, String>> remove(@PathVariable Long postId) {
        postService.deletePost(postId);
        return ResponseEntity.ok(Map.of("message", "Post removed"));
    }
}
