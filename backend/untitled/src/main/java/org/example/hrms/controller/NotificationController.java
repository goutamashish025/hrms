package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.NotificationDTOs.NotificationDTO;
import org.example.hrms.service.NotificationService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class NotificationController {

    private final NotificationService notificationService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping
    public ApiResponse<List<NotificationDTO>> getMyNotifications() {
        List<NotificationDTO> list = notificationService.getMyNotifications(getLoggedInEmail());
        return new ApiResponse<>("success", "Notifications retrieved", list);
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> getUnreadCount() {
        long count = notificationService.getUnreadCount(getLoggedInEmail());
        return new ApiResponse<>("success", "Unread count retrieved", Map.of("unreadCount", count));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id, getLoggedInEmail());
        return new ApiResponse<>("success", "Marked as read", null);
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> markAllAsRead() {
        notificationService.markAllAsRead(getLoggedInEmail());
        return new ApiResponse<>("success", "All notifications marked as read", null);
    }
}
