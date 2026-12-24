package com.socialapp.backend.dto;

import com.socialapp.backend.enums.Gender;
import com.socialapp.backend.enums.Role;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {

    private Long id;
    private String username;
    private String email;
    private Role role;
    private boolean active;

    private String firstName;
    private String lastName;
    private String bio;
    private String profilePictureUrl;
    private String coverPhotoUrl;
    private Gender gender;
    private LocalDate dateOfBirth;
    private String location;
    private String hometown;
    private String work;
    private String education;
    private String website;

    private Instant createdAt;
}
