package com.socialapp.backend.service;

import com.socialapp.backend.dto.CreatePostDTO;
import com.socialapp.backend.dto.FeedResponseDTO;
import com.socialapp.backend.dto.PostResponseDTO;
import com.socialapp.backend.dto.UpdatePostDTO;
import com.socialapp.backend.entity.Post;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.enums.FriendshipStatus;
import com.socialapp.backend.enums.PostPrivacy;
import com.socialapp.backend.exception.BadRequestException;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.exception.UnauthorizedException;
import com.socialapp.backend.repository.FriendshipRepository;
import com.socialapp.backend.repository.PostRepository;
import com.socialapp.backend.repository.UserRepository;
import com.socialapp.backend.util.DtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;
    private final ModelMapper modelMapper;
    private final DtoMapper dtoMapper;

    @Transactional
    public PostResponseDTO createPost(Long authorId, CreatePostDTO request) {
        boolean hasContent = request.getContent() != null && !request.getContent().isBlank();
        boolean hasImage = request.getImageUrl() != null && !request.getImageUrl().isBlank();
        boolean hasVideo = request.getVideoUrl() != null && !request.getVideoUrl().isBlank();
        if (!hasContent && !hasImage && !hasVideo) {
            throw new BadRequestException("Post must contain text, an image URL, or a video URL");
        }

        User author = userRepository.findById(authorId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + authorId));
        Post post = modelMapper.map(request, Post.class);
        post.setAuthor(author);
        post.setPrivacy(request.getPrivacy() != null ? request.getPrivacy() : PostPrivacy.PUBLIC);

        Post saved = postRepository.save(post);
        return dtoMapper.toPostResponseDTO(saved, author.getId());
    }

    @Transactional(readOnly = true)
    public PostResponseDTO getPostById(Long postId, Long viewerId) {
        Post post = findPostOrThrow(postId);
        validateCanView(post, viewerId);
        return dtoMapper.toPostResponseDTO(post, viewerId);
    }

    @Transactional(readOnly = true)
    public FeedResponseDTO getUserPosts(Long userId, Long viewerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> postPage;

        if (viewerId != null && viewerId.equals(userId)) {
            postPage = postRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable);
        } else {
            boolean isFriend = viewerId != null && friendshipRepository.findBetweenUsers(viewerId, userId)
                .map(f -> f.getStatus() == FriendshipStatus.ACCEPTED)
                .orElse(false);

            if (isFriend) {
                postPage = postRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable);
                List<PostResponseDTO> visible = postPage.getContent().stream()
                    .filter(p -> p.getPrivacy() != PostPrivacy.ONLY_ME)
                    .map(p -> dtoMapper.toPostResponseDTO(p, viewerId))
                    .toList();
                return FeedResponseDTO.builder()
                    .posts(visible)
                    .page(postPage.getNumber())
                    .size(postPage.getSize())
                    .totalElements(postPage.getTotalElements())
                    .totalPages(postPage.getTotalPages())
                    .last(postPage.isLast())
                    .build();
            }
            postPage = postRepository.findByAuthorIdAndPrivacyOrderByCreatedAtDesc(
                userId,
                PostPrivacy.PUBLIC,
                pageable
            );
        }

        return FeedResponseDTO.builder()
            .posts(postPage.getContent().stream()
                .map(p -> dtoMapper.toPostResponseDTO(p, viewerId))
                .toList())
            .page(postPage.getNumber())
            .size(postPage.getSize())
            .totalElements(postPage.getTotalElements())
            .totalPages(postPage.getTotalPages())
            .last(postPage.isLast())
            .build();
    }

    @Transactional
    public PostResponseDTO updatePost(Long postId, Long authorId, UpdatePostDTO request) {
        Post post = findPostOrThrow(postId);
        if (!post.getAuthor().getId().equals(authorId)) {
            throw new UnauthorizedException("You can only edit your own posts");
        }

        modelMapper.map(request, post);
        Post updated = postRepository.save(post);
        return dtoMapper.toPostResponseDTO(updated, authorId);
    }

    @Transactional
    public void deletePost(Long postId, Long authorId) {
        Post post = findPostOrThrow(postId);
        if (!post.getAuthor().getId().equals(authorId)) {
            throw new UnauthorizedException("You can only delete your own posts");
        }
        postRepository.delete(post);
    }

    private Post findPostOrThrow(Long postId) {
        return postRepository.findById(postId)
            .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
    }

    private void validateCanView(Post post, Long viewerId) {
        if (post.getPrivacy() == PostPrivacy.PUBLIC) {
            return;
        }
        if (viewerId != null && post.getAuthor().getId().equals(viewerId)) {
            return;
        }
        if (viewerId != null && post.getPrivacy() == PostPrivacy.FRIENDS) {
            boolean isFriend = friendshipRepository.findBetweenUsers(viewerId, post.getAuthor().getId())
                .map(f -> f.getStatus() == FriendshipStatus.ACCEPTED)
                .orElse(false);
            if (isFriend) {
                return;
            }
        }
        throw new UnauthorizedException("You do not have permission to view this post");
    }
}
