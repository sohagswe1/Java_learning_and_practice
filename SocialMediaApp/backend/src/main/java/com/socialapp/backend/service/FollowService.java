package com.socialapp.backend.service;

import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.entity.Follow;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.enums.NotificationType;
import com.socialapp.backend.exception.BadRequestException;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.repository.FollowRepository;
import com.socialapp.backend.repository.UserRepository;
import com.socialapp.backend.security.SecurityUtils;
import com.socialapp.backend.util.DtoMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Transactional
    public Map<String, Object> followUser(Long targetUserId) {
        User current = securityUtils.getCurrentUser();
        if (current.getId().equals(targetUserId)) {
            throw new BadRequestException("You cannot follow yourself");
        }
        User target = userRepository.findById(targetUserId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + targetUserId));

        if (followRepository.existsByFollowerIdAndFollowingId(current.getId(), targetUserId)) {
            throw new BadRequestException("You are already following this user");
        }

        Follow saved = followRepository.save(new Follow(current, target));

        notificationService.createNotification(
            target,
            current,
            NotificationType.FOLLOW,
            current.getUsername() + " started following you",
            saved.getId()
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("following", true);
        result.put("followerCount", followRepository.countByFollowingId(targetUserId));
        return result;
    }

    @Transactional
    public Map<String, Object> unfollowUser(Long targetUserId) {
        Long currentId = securityUtils.getCurrentUserId();
        if (!followRepository.existsByFollowerIdAndFollowingId(currentId, targetUserId)) {
            throw new ResourceNotFoundException("You are not following this user");
        }
        followRepository.deleteByFollowerIdAndFollowingId(currentId, targetUserId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("following", false);
        result.put("followerCount", followRepository.countByFollowingId(targetUserId));
        return result;
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getFollowers(Long userId, int page, int size) {
        Page<Follow> follows = followRepository.findByFollowingId(userId, PageRequest.of(page, size));
        return follows.getContent().stream()
            .map(f -> dtoMapper.toUserResponseDTO(f.getFollower()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getFollowing(Long userId, int page, int size) {
        Page<Follow> follows = followRepository.findByFollowerId(userId, PageRequest.of(page, size));
        return follows.getContent().stream()
            .map(f -> dtoMapper.toUserResponseDTO(f.getFollowing()))
            .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getFollowCounts(Long userId) {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("followers", followRepository.countByFollowingId(userId));
        counts.put("following", followRepository.countByFollowerId(userId));
        return counts;
    }
}
