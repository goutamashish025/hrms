package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.NotificationDTOs.NotificationDTO;
import org.example.hrms.model.AppNotification;
import org.example.hrms.model.User;
import org.example.hrms.repository.AppNotificationRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final AppNotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public AppNotification notify(User recipient, String title, String message, String type, String linkUrl) {
        if (recipient == null) return null;
        AppNotification notification = AppNotification.builder()
                .recipient(recipient)
                .title(title)
                .message(message)
                .type(type)
                .linkUrl(linkUrl)
                .read(false)
                .build();
        return notificationRepository.save(notification);
    }

    public List<NotificationDTO> getMyNotifications(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        return notificationRepository.findTop20ByRecipientIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public long getUnreadCount(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        return notificationRepository.countByRecipientIdAndReadFalse(user.getId());
    }

    @Transactional
    public void markAsRead(Long id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        AppNotification notif = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
        if (notif.getRecipient().getId().equals(user.getId())) {
            notif.setRead(true);
            notificationRepository.save(notif);
        }
    }

    @Transactional
    public void markAllAsRead(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        List<AppNotification> list = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(user.getId());
        for (AppNotification notif : list) {
            if (!notif.isRead()) {
                notif.setRead(true);
                notificationRepository.save(notif);
            }
        }
    }

    private NotificationDTO mapToDTO(AppNotification n) {
        return NotificationDTO.builder()
                .id(n.getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType())
                .linkUrl(n.getLinkUrl())
                .read(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
