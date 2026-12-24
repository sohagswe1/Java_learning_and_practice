package com.socialapp.backend.util;

import com.socialapp.backend.dto.CommentResponseDTO;
import com.socialapp.backend.dto.PostResponseDTO;
import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.entity.Comment;
import com.socialapp.backend.entity.Like;
import com.socialapp.backend.entity.Post;
import com.socialapp.backend.entity.Profile;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.repository.CommentRepository;
import com.socialapp.backend.repository.LikeRepository;
import com.socialapp.backend.repository.ProfileRepository;
import com.socialapp.backend.repository.ReplyRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DtoMapper {

    private final ModelMapper modelMapper;
    private final ProfileRepository profileRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;
    private final ReplyRepository replyRepository;

    public UserResponseDTO toUserResponseDTO(User user) {
        UserResponseDTO dto = modelMapper.map(user, UserResponseDTO.class);
        Profile profile = profileRepository.findByUserId(user.getId()).orElse(null);
        if (profile != null) {
            dto.setFirstName(profile.getFirstName());
            dto.setLastName(profile.getLastName());
            dto.setBio(profile.getBio());
            dto.setProfilePictureUrl(profile.getProfilePictureUrl());
            dto.setCoverPhotoUrl(profile.getCoverPhotoUrl());
            dto.setGender(profile.getGender());
            dto.setDateOfBirth(profile.getDateOfBirth());
            dto.setLocation(profile.getLocation());
            dto.setHometown(profile.getHometown());
            dto.setWork(profile.getWork());
            dto.setEducation(profile.getEducation());
            dto.setWebsite(profile.getWebsite());
        }
        return dto;
    }

    public PostResponseDTO toPostResponseDTO(Post post, Long currentUserId) {
        PostResponseDTO dto = modelMapper.map(post, PostResponseDTO.class);
        User author = post.getAuthor();
        dto.setAuthorId(author.getId());
        dto.setAuthorUsername(author.getUsername());

        Profile profile = profileRepository.findByUserId(author.getId()).orElse(null);
        dto.setAuthorFullName(buildFullName(author, profile));
        dto.setAuthorProfilePictureUrl(profile != null ? profile.getProfilePictureUrl() : null);

        dto.setLikeCount(likeRepository.countByPostId(post.getId()));
        dto.setCommentCount(commentRepository.countByPostId(post.getId()));

        if (currentUserId != null) {
            Optional<Like> userLike = likeRepository.findByUserIdAndPostId(currentUserId, post.getId());
            dto.setLikedByCurrentUser(userLike.isPresent());
            dto.setCurrentUserReaction(userLike.map(Like::getReactionType).orElse(null));
        }
        return dto;
    }

    public CommentResponseDTO toCommentResponseDTO(Comment comment, Long currentUserId) {
        CommentResponseDTO dto = modelMapper.map(comment, CommentResponseDTO.class);
        dto.setPostId(comment.getPost().getId());

        User author = comment.getAuthor();
        dto.setAuthorId(author.getId());
        dto.setAuthorUsername(author.getUsername());

        Profile profile = profileRepository.findByUserId(author.getId()).orElse(null);
        dto.setAuthorFullName(buildFullName(author, profile));
        dto.setAuthorProfilePictureUrl(profile != null ? profile.getProfilePictureUrl() : null);

        dto.setLikeCount(likeRepository.countByCommentId(comment.getId()));
        dto.setReplyCount(replyRepository.countByCommentId(comment.getId()));
        dto.setLikedByCurrentUser(
            currentUserId != null && likeRepository.existsByUserIdAndCommentId(currentUserId, comment.getId())
        );
        return dto;
    }

    public String buildFullName(User user, Profile profile) {
        if (profile == null) {
            return user.getUsername();
        }
        String first = profile.getFirstName() != null ? profile.getFirstName().trim() : "";
        String last = profile.getLastName() != null ? profile.getLastName().trim() : "";
        String combined = (first + " " + last).trim();
        return combined.isEmpty() ? user.getUsername() : combined;
    }
}
