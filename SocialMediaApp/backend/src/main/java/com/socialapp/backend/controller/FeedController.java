package com.socialapp.backend.controller;

import com.socialapp.backend.dto.FeedResponseDTO;
import com.socialapp.backend.service.FeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {

    private final FeedService feedService;

    @GetMapping
    public ResponseEntity<FeedResponseDTO> home(
        @RequestParam Long userId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(feedService.getHomeFeed(userId, page, size));
    }

    @GetMapping("/public")
    public ResponseEntity<FeedResponseDTO> explore(
        @RequestParam(required = false) Long viewerId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(feedService.getPublicFeed(viewerId, page, size));
    }
}
