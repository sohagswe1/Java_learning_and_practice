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
    private final DtoMapper dtoMapper;

    @Transactional
    public Map<String, Object> sendFriendRequest(Long requesterId, Long targetUserId) {
        if (requesterId.equals(targetUserId)) {
            throw new BadRequestException("You cannot send a friend request to yourself");
        }
        User requester = userRepository.findById(requesterId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + requesterId));
        User target = userRepository.findById(targetUserId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + targetUserId));

        if (friendshipRepository.findBetweenUsers(requesterId, targetUserId).isPresent()) {
            throw new BadRequestException("A friendship or request already exists between these users");
        }

        Friendship saved = friendshipRepository.save(new Friendship(requester, target));

        notificationService.createNotification(
            target,
            requester,
            NotificationType.FRIEND_REQUEST,
            requester.getUsername() + " sent you a friend request",
            saved.getId()
        );

        return toFriendshipMap(saved);
    }

    @Transactional
    public Map<String, Object> acceptFriendRequest(Long friendshipId, Long userId) {
        User current = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Friendship friendship = friendshipRepository.findById(friendshipId)
            .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        if (!friendship.getAddressee().getId().equals(userId)) {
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
    public Map<String, Object> rejectFriendRequest(Long friendshipId, Long userId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
            .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        if (!friendship.getAddressee().getId().equals(userId)) {
            throw new UnauthorizedException("Only the recipient can reject this friend request");
        }
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new BadRequestException("Friend request is no longer pending");
        }

        friendship.setStatus(FriendshipStatus.REJECTED);
        return toFriendshipMap(friendshipRepository.save(friendship));
    }

    @Transactional
    public void unfriend(Long userId, Long targetUserId) {
        Friendship friendship = friendshipRepository.findBetweenUsers(userId, targetUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Friendship not found"));
        friendshipRepository.delete(friendship);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getFriends(Long userId) {
        return friendshipRepository.findByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED)
            .stream()
            .map(f -> f.getRequester().getId().equals(userId) ? f.getAddressee() : f.getRequester())
            .map(dtoMapper::toUserResponseDTO)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPendingRequests(Long userId) {
        return friendshipRepository.findByAddresseeIdAndStatusOrderByCreatedAtDesc(
                userId,
                FriendshipStatus.PENDING
            )
            .stream()
            .map(this::toFriendshipMap)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSentRequests(Long userId) {
        return friendshipRepository.findByRequesterIdAndStatusOrderByCreatedAtDesc(
                userId,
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
