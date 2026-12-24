package com.socialapp.backend.dto;

import com.socialapp.backend.enums.PostPrivacy;
import com.socialapp.backend.enums.ReactionType;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostResponseDTO {

    private Long id;

    private Long authorId;
    private String authorUsername;
    private String authorFullName;
    private String authorProfilePictureUrl;

    private String content;
    private String imageUrl;
    private String videoUrl;
    private PostPrivacy privacy;

    private long likeCount;
    private long commentCount;
    private boolean likedByCurrentUser;
    private ReactionType currentUserReaction;

    private Instant createdAt;
    private Instant updatedAt;
}
