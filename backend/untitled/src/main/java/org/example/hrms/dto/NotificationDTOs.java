package org.example.hrms.dto;

import lombok.*;
import java.time.LocalDateTime;

public class NotificationDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NotificationDTO {
        private Long id;
        private String title;
        private String message;
        private String type;
        private String linkUrl;
        private boolean read;
        private LocalDateTime createdAt;
    }
}
