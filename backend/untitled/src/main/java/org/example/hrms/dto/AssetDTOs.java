package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AssetDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AssetItemDTO {
        private Long id;
        private String assetTag;
        private String name;
        private String category;
        private String serialNumber;
        private Long assignedToId;
        private String assignedToName;
        private String assignedToCode;
        private String assignedToDept;
        private LocalDate allocatedDate;
        private LocalDate returnDate;
        private String status;
        private String conditionState;
        private String specifications;
        private String notes;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateAssetRequest {
        private String assetTag;
        private String name;
        private String category;
        private String serialNumber;
        private String specifications;
        private String conditionState;
        private String notes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllocateAssetRequest {
        private Long assetId;
        private Long employeeId;
        private LocalDate allocatedDate;
        private String notes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReturnAssetRequest {
        private Long assetId;
        private LocalDate returnDate;
        private String conditionState;
        private String notes;
    }
}
