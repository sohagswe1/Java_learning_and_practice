package com.socialapp.backend.controller;

import com.socialapp.backend.dto.CommentResponseDTO;
import com.socialapp.backend.dto.CreateCommentDTO;
import com.socialapp.backend.service.CommentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/post/{postId}")
    public ResponseEntity<CommentResponseDTO> create(
        @PathVariable Long postId,
        @Valid @RequestBody CreateCommentDTO body
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(postId, body));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<CommentResponseDTO>> listForPost(
        @PathVariable Long postId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(commentService.getCommentsByPost(postId, page, size));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Map<String, String>> removeComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.ok(Map.of("message", "Comment removed"));
    }

    @PostMapping("/{commentId}/replies")
    public ResponseEntity<Map<String, Object>> reply(
        @PathVariable Long commentId,
        @RequestBody Map<String, String> payload
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(commentService.addReply(commentId, payload.get("content")));
    }

    @GetMapping("/{commentId}/replies")
    public ResponseEntity<List<Map<String, Object>>> listReplies(@PathVariable Long commentId) {
        return ResponseEntity.ok(commentService.getRepliesByComment(commentId));
    }

    @DeleteMapping("/replies/{replyId}")
    public ResponseEntity<Map<String, String>> removeReply(@PathVariable Long replyId) {
        commentService.deleteReply(replyId);
        return ResponseEntity.ok(Map.of("message", "Reply removed"));
    }
}
