package com.socialapp.backend.controller;

import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.service.FriendService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendController {

    private final FriendService friendService;

    @PostMapping("/request/{targetUserId}")
    public ResponseEntity<Map<String, Object>> sendRequest(
        @RequestParam Long requesterId,
        @PathVariable Long targetUserId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(friendService.sendFriendRequest(requesterId, targetUserId));
    }

    @PutMapping("/accept/{friendshipId}")
    public ResponseEntity<Map<String, Object>> accept(
        @PathVariable Long friendshipId,
        @RequestParam Long userId
    ) {
        return ResponseEntity.ok(friendService.acceptFriendRequest(friendshipId, userId));
    }

    @PutMapping("/reject/{friendshipId}")
    public ResponseEntity<Map<String, Object>> reject(
        @PathVariable Long friendshipId,
        @RequestParam Long userId
    ) {
        return ResponseEntity.ok(friendService.rejectFriendRequest(friendshipId, userId));
    }

    @DeleteMapping("/{targetUserId}")
    public ResponseEntity<Map<String, String>> removeFriend(
        @RequestParam Long userId,
        @PathVariable Long targetUserId
    ) {
        friendService.unfriend(userId, targetUserId);
        return ResponseEntity.ok(Map.of("message", "Friend removed"));
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> friends(@RequestParam Long userId) {
        return ResponseEntity.ok(friendService.getFriends(userId));
    }

    @GetMapping("/requests/pending")
    public ResponseEntity<List<Map<String, Object>>> incomingRequests(@RequestParam Long userId) {
        return ResponseEntity.ok(friendService.getPendingRequests(userId));
    }

    @GetMapping("/requests/sent")
    public ResponseEntity<List<Map<String, Object>>> outgoingRequests(@RequestParam Long userId) {
        return ResponseEntity.ok(friendService.getSentRequests(userId));
    }
}
