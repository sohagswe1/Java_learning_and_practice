package com.socialapp.backend.service;

import com.socialapp.backend.entity.Notification;
import com.socialapp.backend.entity.User;
import com.socialapp.backend.enums.NotificationType;
import com.socialapp.backend.exception.ResourceNotFoundException;
import com.socialapp.backend.exception.UnauthorizedException;
import com.socialapp.backend.repository.NotificationRepository;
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
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Transactional
    public void createNotification(
        User recipient,
        User actor,
        NotificationType type,
        String message,
        Long referenceId
    ) {
        if (recipient.getId().equals(actor.getId())) {
            return;
        }
        Notification notification = new Notification(recipient, actor, type, message, referenceId);
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMyNotifications(int page, int size) {
        Long currentId = securityUtils.getCurrentUserId();
        Page<Notification> notifications = notificationRepository
            .findByRecipientIdOrderByCreatedAtDesc(currentId, PageRequest.of(page, size));
        return notifications.getContent().stream()
            .map(this::toNotificationMap)
            .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount() {
        Long currentId = securityUtils.getCurrentUserId();
        return notificationRepository.countByRecipientIdAndIsReadFalse(currentId);
    }

    @Transactional
    public Map<String, Object> markAsRead(Long notificationId) {
        Long currentId = securityUtils.getCurrentUserId();
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getRecipient().getId().equals(currentId)) {
            throw new UnauthorizedException("You cannot modify this notification");
        }
        notification.setRead(true);
        return toNotificationMap(notificationRepository.save(notification));
    }

    @Transactional
    public int markAllAsRead() {
        Long currentId = securityUtils.getCurrentUserId();
        return notificationRepository.markAllAsReadByRecipientId(currentId);
    }

    private Map<String, Object> toNotificationMap(Notification n) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", n.getId());
        map.put("type", n.getType());
        map.put("message", n.getMessage());
        map.put("referenceId", n.getReferenceId());
        map.put("read", n.isRead());
        map.put("actor", dtoMapper.toUserResponseDTO(n.getActor()));
        map.put("createdAt", n.getCreatedAt());
        return map;
    }
}
