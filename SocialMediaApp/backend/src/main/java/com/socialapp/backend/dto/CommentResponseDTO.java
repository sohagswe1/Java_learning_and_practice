package com.socialapp.backend.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponseDTO {

    private Long id;
    private Long postId;

    private Long authorId;
    private String authorUsername;
    private String authorFullName;
    private String authorProfilePictureUrl;

    private String content;
    private String imageUrl;

    private long likeCount;
    private long replyCount;
    private boolean likedByCurrentUser;

    private Instant createdAt;
    private Instant updatedAt;
}
