package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class KudosDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SendKudosRequestDTO {
        private Long receiverId;
        private String badge;
        private String message;
        private Integer points;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RedeemItemRequestDTO {
        private Long rewardItemId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class KudoFeedItemDTO {
        private Long id;
        private Long senderId;
        private String senderName;
        private String senderCode;
        private Long receiverId;
        private String receiverName;
        private String receiverCode;
        private String receiverDepartment;
        private String badge;
        private String message;
        private Integer pointsAwarded;
        private Integer likesCount;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RewardItemDTO {
        private Long id;
        private String name;
        private String category;
        private Integer costPoints;
        private String icon;
        private String description;
        private Integer stockQuantity;
        private Boolean active;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LeaderboardUserDTO {
        private Long userId;
        private String name;
        private String code;
        private String department;
        private Integer totalKudosReceived;
        private Integer totalPointsEarned;
        private String topBadge;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class KudosWalletSummaryDTO {
        private Integer balancePoints;
        private Integer totalPointsEarned;
        private Integer totalPointsSpent;
        private Integer kudosReceivedCount;
        private Integer kudosGivenCount;
    }
}
