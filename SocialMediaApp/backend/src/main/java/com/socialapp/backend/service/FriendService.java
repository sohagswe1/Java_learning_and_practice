package com.socialapp.backend.service;

import com.socialapp.backend.dto.UserResponseDTO;
import com.socialapp.backend.entity.Friendship;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.enums.FriendshipStatus;
import com.socialapp.backend.enums.NotificationType;
import com.socialapp.backend.exception.BadRequestException;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.exception.UnauthorizedException;
import com.socialapp.backend.repository.FriendshipRepository;
import com.socialapp.backend.repository.UserRepository;
import com.socialapp.backend.security.SecurityUtils;
import com.socialapp.backend.util.DtoMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FriendService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Transactional
    public Map<String, Object> sendFriendRequest(Long targetUserId) {
        User current = securityUtils.getCurrentUser();
        if (current.getId().equals(targetUserId)) {
            throw new BadRequestException("You cannot send a friend request to yourself");
        }
        User target = userRepository.findById(targetUserId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + targetUserId));

        if (friendshipRepository.findBetweenUsers(current.getId(), targetUserId).isPresent()) {
            throw new BadRequestException("A friendship or request already exists between these users");
        }

        Friendship saved = friendshipRepository.save(new Friendship(current, target));

        notificationService.createNotification(
            target,
            current,
            NotificationType.FRIEND_REQUEST,
            current.getUsername() + " sent you a friend request",
            saved.getId()
        );

        return toFriendshipMap(saved);
    }

    @Transactional
    public Map<String, Object> acceptFriendRequest(Long friendshipId) {
        User current = securityUtils.getCurrentUser();
        Friendship friendship = friendshipRepository.findById(friendshipId)
            .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        if (!friendship.getAddressee().getId().equals(current.getId())) {
            throw new UnauthorizedException("Only the recipient can accept this friend request");
        }
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new BadRequestException("Friend request is no longer pending");
        }

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        Friendship saved = friendshipRepository.save(friendship);

        notificationService.createNotification(
            friendship.getRequester(),
            current,
            NotificationType.FRIEND_ACCEPT,
            current.getUsername() + " accepted your friend request",
            saved.getId()
        );

        return toFriendshipMap(saved);
    }

    @Transactional
    public Map<String, Object> rejectFriendRequest(Long friendshipId) {
        Long currentId = securityUtils.getCurrentUserId();
        Friendship friendship = friendshipRepository.findById(friendshipId)
            .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        if (!friendship.getAddressee().getId().equals(currentId)) {
            throw new UnauthorizedException("Only the recipient can reject this friend request");
        }
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new BadRequestException("Friend request is no longer pending");
        }

        friendship.setStatus(FriendshipStatus.REJECTED);
        return toFriendshipMap(friendshipRepository.save(friendship));
    }

    @Transactional
    public void unfriend(Long targetUserId) {
        Long currentId = securityUtils.getCurrentUserId();
        Friendship friendship = friendshipRepository.findBetweenUsers(currentId, targetUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Friendship not found"));
        friendshipRepository.delete(friendship);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getMyFriends() {
        Long currentId = securityUtils.getCurrentUserId();
        return friendshipRepository.findByUserIdAndStatus(currentId, FriendshipStatus.ACCEPTED)
            .stream()
            .map(f -> f.getRequester().getId().equals(currentId) ? f.getAddressee() : f.getRequester())
            .map(dtoMapper::toUserResponseDTO)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPendingRequests() {
        Long currentId = securityUtils.getCurrentUserId();
        return friendshipRepository.findByAddresseeIdAndStatusOrderByCreatedAtDesc(
                currentId,
                FriendshipStatus.PENDING
            )
            .stream()
            .map(this::toFriendshipMap)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSentRequests() {
        Long currentId = securityUtils.getCurrentUserId();
        return friendshipRepository.findByRequesterIdAndStatusOrderByCreatedAtDesc(
                currentId,
                FriendshipStatus.PENDING
            )
            .stream()
            .map(this::toFriendshipMap)
            .toList();
    }

    private Map<String, Object> toFriendshipMap(Friendship f) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", f.getId());
        map.put("requester", dtoMapper.toUserResponseDTO(f.getRequester()));
        map.put("addressee", dtoMapper.toUserResponseDTO(f.getAddressee()));
        map.put("status", f.getStatus());
        map.put("createdAt", f.getCreatedAt());
        map.put("updatedAt", f.getUpdatedAt());
        return map;
    }
}
