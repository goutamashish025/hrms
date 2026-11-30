package org.example.hrms.dto;

import lombok.*;
import java.time.LocalDateTime;

public class GeofenceDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OfficeBranchDTO {
        private Long id;
        private String branchName;
        private String city;
        private String country;
        private Double latitude;
        private Double longitude;
        private Double radiusMeters;
        private String currencyCode;
        private boolean isHq;
        private String timezone;
        private Integer employeeCount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeofenceCheckInRequest {
        private Long branchId;
        private Double userLatitude;
        private Double userLongitude;
        private String punchType; // CHECK_IN, CHECK_OUT
        private String selfieData; // optional base64 or url
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PunchRecordDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String branchName;
        private String punchType;
        private Double latitude;
        private Double longitude;
        private Double distanceMeters;
        private boolean withinGeofence;
        private Double workHoursToday;
        private Double overtimeHours;
        private Double compOffEarned;
        private LocalDateTime punchTime;
    }
}
