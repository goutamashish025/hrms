package org.example.hrms.dto;

import lombok.*;
import java.time.LocalDateTime;

public class AuditLogDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuditLogDTO {
        private Long id;
        private String actorEmail;
        private String actorRole;
        private String actionType;
        private String entityType;
        private Long entityId;
        private String details;
        private String ipAddress;
        private LocalDateTime timestamp;
    }
}
