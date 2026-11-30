package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class HelpdeskDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TicketSummaryDTO {
        private Long id;
        private String ticketNumber;
        private String title;
        private String category;
        private String priority;
        private String status;
        private Long requesterId;
        private String requesterName;
        private String requesterCode;
        private String requesterDept;
        private Long assignedToId;
        private String assignedToName;
        private String description;
        private String resolutionNotes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime resolvedAt;
        private int commentCount;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TicketDetailDTO {
        private Long id;
        private String ticketNumber;
        private String title;
        private String category;
        private String priority;
        private String status;
        private Long requesterId;
        private String requesterName;
        private String requesterCode;
        private String requesterDept;
        private Long assignedToId;
        private String assignedToName;
        private String description;
        private String resolutionNotes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime resolvedAt;
        private List<CommentDTO> comments;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CommentDTO {
        private Long id;
        private Long authorId;
        private String authorName;
        private String authorRole;
        private String message;
        private boolean internalOnly;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateTicketRequest {
        private String title;
        private String category;
        private String priority;
        private String description;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateTicketStatusRequest {
        private String status; // IN_PROGRESS, RESOLVED, CLOSED
        private Long assignedToId;
        private String resolutionNotes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddCommentRequest {
        private String message;
        private boolean internalOnly;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HelpdeskStatsDTO {
        private long totalTickets;
        private long openTickets;
        private long inProgressTickets;
        private long resolvedTickets;
        private long urgentTickets;
    }
}
