package com.socialapp.backend.controller;

import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.dto.UserUpdateDTO;
import com.socialapp.backend.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> getProfileByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(profileService.getProfileByUserId(userId));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> updateProfile(
        @PathVariable Long userId,
        @Valid @RequestBody UserUpdateDTO request
    ) {
        return ResponseEntity.ok(profileService.updateProfile(userId, request));
    }
}
