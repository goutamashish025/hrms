package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class DeskBookingDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReserveDeskRequestDTO {
        private Long deskId;
        private LocalDate date;
        private String slot; // FULL_DAY, MORNING, AFTERNOON
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReserveRoomRequestDTO {
        private Long roomId;
        private LocalDate date;
        private LocalTime startTime;
        private LocalTime endTime;
        private String meetingTitle;
        private Integer attendeeCount;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WorkplaceDeskDTO {
        private Long id;
        private Long branchId;
        private String branchName;
        private String deskCode;
        private Integer floorNumber;
        private String deskType;
        private String status;

        // Current reservation info
        private Boolean isReserved;
        private String reservedByName;
        private String reservedByCode;
        private String reservationSlot;
        private Long reservationId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MeetingRoomDTO {
        private Long id;
        private Long branchId;
        private String branchName;
        private String roomName;
        private Integer capacity;
        private String features;
        private String status;
        private List<RoomReservationDTO> todayReservations;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RoomReservationDTO {
        private Long id;
        private Long roomId;
        private String roomName;
        private String bookedByName;
        private LocalDate date;
        private LocalTime startTime;
        private LocalTime endTime;
        private String meetingTitle;
        private Integer attendeeCount;
        private String status;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DeskReservationHistoryDTO {
        private Long id;
        private Long deskId;
        private String deskCode;
        private String branchName;
        private String deskType;
        private Integer floorNumber;
        private LocalDate reservationDate;
        private String slot;
        private String status;
        private LocalDateTime createdAt;
    }
}
