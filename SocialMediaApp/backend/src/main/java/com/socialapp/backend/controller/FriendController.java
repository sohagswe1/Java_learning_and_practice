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
    public ResponseEntity<Map<String, Object>> sendRequest(@PathVariable Long targetUserId) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(friendService.sendFriendRequest(targetUserId));
    }

    @PutMapping("/accept/{friendshipId}")
    public ResponseEntity<Map<String, Object>> accept(@PathVariable Long friendshipId) {
        return ResponseEntity.ok(friendService.acceptFriendRequest(friendshipId));
    }

    @PutMapping("/reject/{friendshipId}")
    public ResponseEntity<Map<String, Object>> reject(@PathVariable Long friendshipId) {
        return ResponseEntity.ok(friendService.rejectFriendRequest(friendshipId));
    }

    @DeleteMapping("/{targetUserId}")
    public ResponseEntity<Map<String, String>> removeFriend(@PathVariable Long targetUserId) {
        friendService.unfriend(targetUserId);
        return ResponseEntity.ok(Map.of("message", "Friend removed"));
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> friends() {
        return ResponseEntity.ok(friendService.getMyFriends());
    }

    @GetMapping("/requests/pending")
    public ResponseEntity<List<Map<String, Object>>> incomingRequests() {
        return ResponseEntity.ok(friendService.getPendingRequests());
    }

    @GetMapping("/requests/sent")
    public ResponseEntity<List<Map<String, Object>>> outgoingRequests() {
        return ResponseEntity.ok(friendService.getSentRequests());
    }
}
