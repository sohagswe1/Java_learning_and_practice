package com.socialapp.backend.controller;

import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.service.FollowService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/follows")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    @PostMapping("/{targetUserId}")
    public ResponseEntity<Map<String, Object>> follow(
        @RequestParam Long followerId,
        @PathVariable Long targetUserId
    ) {
        return ResponseEntity.ok(followService.followUser(followerId, targetUserId));
    }

    @DeleteMapping("/{targetUserId}")
    public ResponseEntity<Map<String, Object>> unfollow(
        @RequestParam Long followerId,
        @PathVariable Long targetUserId
    ) {
        return ResponseEntity.ok(followService.unfollowUser(followerId, targetUserId));
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<List<UserResponseDTO>> followers(
        @PathVariable Long userId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(followService.getFollowers(userId, page, size));
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<List<UserResponseDTO>> following(
        @PathVariable Long userId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(followService.getFollowing(userId, page, size));
    }

    @GetMapping("/{userId}/counts")
    public ResponseEntity<Map<String, Long>> counts(@PathVariable Long userId) {
        return ResponseEntity.ok(followService.getFollowCounts(userId));
    }
}
