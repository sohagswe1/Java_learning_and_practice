package com.socialapp.backend.dto;

import com.socialapp.backend.enums.PostPrivacy;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostDTO {

    private String content;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String imageUrl;

    @Size(max = 500, message = "Video URL must not exceed 500 characters")
    private String videoUrl;

    @Builder.Default
    private PostPrivacy privacy = PostPrivacy.PUBLIC;
}
