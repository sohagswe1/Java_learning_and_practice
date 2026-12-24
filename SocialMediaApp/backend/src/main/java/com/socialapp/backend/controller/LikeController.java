package com.socialapp.backend.controller;

import com.socialapp.backend.enums.ReactionType;
import com.socialapp.backend.service.LikeService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/post/{postId}")
    public ResponseEntity<Map<String, Object>> reactPost(
        @PathVariable Long postId,
        @RequestParam Long userId,
        @RequestParam(defaultValue = "LIKE") ReactionType reactionType
    ) {
        return ResponseEntity.ok(likeService.togglePostLike(postId, userId, reactionType));
    }

    @GetMapping("/post/{postId}/count")
    public ResponseEntity<Map<String, Long>> postLikeTotal(@PathVariable Long postId) {
        return ResponseEntity.ok(Map.of("likeCount", likeService.getPostLikeCount(postId)));
    }

    @PostMapping("/comment/{commentId}")
    public ResponseEntity<Map<String, Object>> reactComment(
        @PathVariable Long commentId,
        @RequestParam Long userId,
        @RequestParam(defaultValue = "LIKE") ReactionType reactionType
    ) {
        return ResponseEntity.ok(likeService.toggleCommentLike(commentId, userId, reactionType));
    }

    @PostMapping("/reply/{replyId}")
    public ResponseEntity<Map<String, Object>> reactReply(
        @PathVariable Long replyId,
        @RequestParam Long userId,
        @RequestParam(defaultValue = "LIKE") ReactionType reactionType
    ) {
        return ResponseEntity.ok(likeService.toggleReplyLike(replyId, userId, reactionType));
    }
}
