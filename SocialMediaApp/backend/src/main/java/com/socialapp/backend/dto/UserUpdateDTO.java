package com.socialapp.backend.dto;

import com.socialapp.backend.enums.Gender;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {

    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;

    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;

    @Size(max = 1000, message = "Bio must not exceed 1000 characters")
    private String bio;

    @Size(max = 500, message = "Profile picture URL must not exceed 500 characters")
    private String profilePictureUrl;

    @Size(max = 500, message = "Cover photo URL must not exceed 500 characters")
    private String coverPhotoUrl;

    private Gender gender;

    private LocalDate dateOfBirth;

    @Size(max = 150, message = "Location must not exceed 150 characters")
    private String location;

    @Size(max = 150, message = "Hometown must not exceed 150 characters")
    private String hometown;

    @Size(max = 150, message = "Work must not exceed 150 characters")
    private String work;

    @Size(max = 150, message = "Education must not exceed 150 characters")
    private String education;

    @Size(max = 300, message = "Website must not exceed 300 characters")
    private String website;
}
