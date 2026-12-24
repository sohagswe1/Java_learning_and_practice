package com.socialapp.backend.controller;

import com.socialapp.backend.dto.PostResponseDTO;
import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.service.SearchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDTO>> users(
        @RequestParam("q") String query,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(searchService.searchUsers(query, page, size));
    }

    @GetMapping("/posts")
    public ResponseEntity<List<PostResponseDTO>> posts(
        @RequestParam("q") String query,
        @RequestParam(required = false) Long viewerId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(searchService.searchPosts(query, viewerId, page, size));
    }
}
