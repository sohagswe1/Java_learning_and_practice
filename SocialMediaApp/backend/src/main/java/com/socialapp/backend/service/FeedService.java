package com.socialapp.backend.service;

import com.socialapp.backend.dto.FeedResponseDTO;
import com.socialapp.backend.dto.PostResponseDTO;
import com.socialapp.backend.entity.Follow;
import com.socialapp.backend.entity.Friendship;
import com.socialapp.backend.entity.Post;
import com.socialapp.backend.enums.FriendshipStatus;
import com.socialapp.backend.enums.PostPrivacy;
import com.socialapp.backend.repository.FollowRepository;
import com.socialapp.backend.repository.FriendshipRepository;
import com.socialapp.backend.repository.PostRepository;
import com.socialapp.backend.security.SecurityUtils;
import com.socialapp.backend.util.DtoMapper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FeedService {

    private final PostRepository postRepository;
    private final FriendshipRepository friendshipRepository;
    private final FollowRepository followRepository;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public FeedResponseDTO getHomeFeed(int page, int size) {
        Long currentId = securityUtils.getCurrentUserId();

        Set<Long> friendIds = new HashSet<>();
        for (Friendship f : friendshipRepository.findByUserIdAndStatus(currentId, FriendshipStatus.ACCEPTED)) {
            Long otherId = f.getRequester().getId().equals(currentId)
                ? f.getAddressee().getId()
                : f.getRequester().getId();
            friendIds.add(otherId);
        }

        Set<Long> authorIds = new HashSet<>(friendIds);
        authorIds.add(currentId);

        Page<Follow> followingPage = followRepository.findByFollowerId(currentId, PageRequest.of(0, 500));
        for (Follow follow : followingPage.getContent()) {
            authorIds.add(follow.getFollowing().getId());
        }

        Page<Post> postPage = postRepository.findByAuthorIdInOrderByCreatedAtDesc(
            new ArrayList<>(authorIds),
            PageRequest.of(page, size)
        );

        List<PostResponseDTO> posts = postPage.getContent().stream()
            .filter(p -> p.getAuthor().getId().equals(currentId)
                || p.getPrivacy() == PostPrivacy.PUBLIC
                || (p.getPrivacy() == PostPrivacy.FRIENDS && friendIds.contains(p.getAuthor().getId())))
            .map(p -> dtoMapper.toPostResponseDTO(p, currentId))
            .toList();

        return FeedResponseDTO.builder()
            .posts(posts)
            .page(postPage.getNumber())
            .size(postPage.getSize())
            .totalElements(postPage.getTotalElements())
            .totalPages(postPage.getTotalPages())
            .last(postPage.isLast())
            .build();
    }

    @Transactional(readOnly = true)
    public FeedResponseDTO getPublicFeed(int page, int size) {
        Long currentId = securityUtils.getCurrentUserId();
        Page<Post> postPage = postRepository.findByPrivacyOrderByCreatedAtDesc(
            PostPrivacy.PUBLIC,
            PageRequest.of(page, size)
        );

        List<PostResponseDTO> posts = postPage.getContent().stream()
            .map(p -> dtoMapper.toPostResponseDTO(p, currentId))
            .toList();

        return FeedResponseDTO.builder()
            .posts(posts)
            .page(postPage.getNumber())
            .size(postPage.getSize())
            .totalElements(postPage.getTotalElements())
            .totalPages(postPage.getTotalPages())
            .last(postPage.isLast())
            .build();
    }
}
