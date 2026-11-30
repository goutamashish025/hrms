package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ShiftSwapDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateSwapRequestDTO {
        private Long requesterRosterId;
        private Long targetPeerId;
        private LocalDate targetDate;
        private Long targetShiftId;
        private String reason;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PeerResponseDTO {
        private String action; // ACCEPT or DECLINE
        private String comment;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ManagerApprovalDTO {
        private String action; // APPROVE or REJECT
        private String comment;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ShiftSwapItemDTO {
        private Long id;
        private Long requesterId;
        private String requesterName;
        private String requesterCode;
        private LocalDate requesterDate;
        private String requesterShiftName;
        private String requesterShiftCode;

        private Long targetPeerId;
        private String targetPeerName;
        private String targetPeerCode;
        private LocalDate targetDate;
        private String targetShiftName;
        private String targetShiftCode;

        private String reason;
        private String peerStatus;
        private String managerStatus;
        private String peerComment;
        private String managerComment;
        private LocalDateTime createdAt;
    }
}
