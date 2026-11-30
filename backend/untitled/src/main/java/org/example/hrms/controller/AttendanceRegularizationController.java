package org.example.hrms.controller;

import lombok.*;
import org.example.hrms.attendance.entity.Attendance;
import org.example.hrms.attendance.enums.AttendanceStatus;
import org.example.hrms.attendance.repository.AttendanceRepository;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.enums.Role;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.AttendanceRegularization;
import org.example.hrms.model.User;
import org.example.hrms.repository.AttendanceRegularizationRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AttendanceRegularizationController {

    private final AttendanceRegularizationRepository regularizationRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApplyRegularizationRequest {
        private LocalDate date;
        private LocalTime checkIn;
        private LocalTime checkOut;
        private String reason;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WorkHoursSummaryDTO {
        private LocalDate date;
        private String checkIn;
        private String checkOut;
        private String grossHoursDisplay;
        private double grossHours;
        private double progressPercent; // out of 8h standard
        private String status; // "FULL_DAY", "HALF_DAY", "SHORT_HOURS", "NOT_PUNCHED"
        private String statusColor; // "success", "warning", "danger", "secondary"
        private String complianceNote;
    }

    // 1. Get Live Daily Work Hours & Progress Tracker
    @GetMapping("/today-work-hours")
    public ResponseEntity<ApiResponse<WorkHoursSummaryDTO>> getTodayWorkHours() {
        User user = getLoggedInUser();
        LocalDate today = LocalDate.now();
        Attendance att = attendanceRepository.findByEmployeeAndDate(user, today).orElse(null);

        if (att == null || att.getCheckIn() == null) {
            WorkHoursSummaryDTO emptyDto = WorkHoursSummaryDTO.builder()
                    .date(today)
                    .checkIn("--:--")
                    .checkOut("--:--")
                    .grossHoursDisplay("0h 00m")
                    .grossHours(0.0)
                    .progressPercent(0.0)
                    .status("NOT_PUNCHED")
                    .statusColor("secondary")
                    .complianceNote("Punch in to begin tracking daily work hours")
                    .build();
            return ResponseEntity.ok(new ApiResponse<>("success", "Work hours loaded", emptyDto));
        }

        LocalTime checkIn = att.getCheckIn();
        LocalTime checkOut = att.getCheckOut() != null ? att.getCheckOut() : LocalTime.now();

        Duration dur = Duration.between(checkIn, checkOut);
        if (dur.isNegative()) {
            dur = Duration.ZERO;
        }

        long hours = dur.toHours();
        long minutes = dur.toMinutesPart();
        double hoursDecimal = hours + (minutes / 60.0);
        double progress = Math.min(100.0, (hoursDecimal / 8.0) * 100.0);

        String status = "FULL_DAY";
        String color = "success";
        String note = "Target 8-hour shift completed! Great job.";

        if (hoursDecimal < 4.0) {
            status = "SHORT_HOURS";
            color = "danger";
            note = "Minimum 4 hours required for half-day attendance credit.";
        } else if (hoursDecimal < 8.0) {
            status = "HALF_DAY";
            color = "warning";
            note = "Half-day completed. Complete 8 hours for full-day credit.";
        }

        WorkHoursSummaryDTO dto = WorkHoursSummaryDTO.builder()
                .date(today)
                .checkIn(checkIn.toString().substring(0, 5))
                .checkOut(att.getCheckOut() != null ? att.getCheckOut().toString().substring(0, 5) : "In Progress")
                .grossHoursDisplay(String.format("%dh %02dm", hours, minutes))
                .grossHours(Math.round(hoursDecimal * 10.0) / 10.0)
                .progressPercent(Math.round(progress))
                .status(status)
                .statusColor(color)
                .complianceNote(note)
                .build();

        return ResponseEntity.ok(new ApiResponse<>("success", "Work hours loaded", dto));
    }

    // 2. Submit Attendance Regularization Request
    @PostMapping("/regularize")
    @Transactional
    public ResponseEntity<ApiResponse<AttendanceRegularization>> applyRegularization(
            @RequestBody ApplyRegularizationRequest req) {
        User user = getLoggedInUser();

        if (req.getDate() == null || req.getCheckIn() == null || req.getCheckOut() == null) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("error", "Date, Check-in, and Check-out are required", null));
        }
        if (req.getCheckOut().isBefore(req.getCheckIn())) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("error", "Check-out time cannot be earlier than check-in time", null));
        }
        if (req.getDate().isAfter(LocalDate.now())) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("error", "Cannot regularize future dates", null));
        }

        AttendanceRegularization reg = AttendanceRegularization.builder()
                .employee(user)
                .regularizationDate(req.getDate())
                .requestedCheckIn(req.getCheckIn())
                .requestedCheckOut(req.getCheckOut())
                .reason(req.getReason() != null ? req.getReason() : "Forgot to punch / Biometric mismatch")
                .status("PENDING")
                .build();

        AttendanceRegularization saved = regularizationRepository.save(reg);
        return ResponseEntity.ok(new ApiResponse<>("success", "Regularization request submitted for manager review", saved));
    }

    // 3. Get My Regularization History
    @GetMapping("/regularizations/my")
    public ResponseEntity<ApiResponse<List<AttendanceRegularization>>> getMyRegularizations() {
        User user = getLoggedInUser();
        List<AttendanceRegularization> list = regularizationRepository.findByEmployeeOrderByRegularizationDateDesc(user);
        return ResponseEntity.ok(new ApiResponse<>("success", "Regularization history loaded", list));
    }

    // 4. Get Pending Regularizations (For Managers / HR)
    @GetMapping("/regularizations/pending")
    public ResponseEntity<ApiResponse<List<AttendanceRegularization>>> getPendingRegularizations() {
        User user = getLoggedInUser();
        List<AttendanceRegularization> list;

        if (user.getRole() == Role.ADMIN || user.getRole() == Role.HR_MANAGER ||
                "mohit@gmail.com".equalsIgnoreCase(user.getEmail()) ||
                "goutamashish025@gmail.com".equalsIgnoreCase(user.getEmail()) ||
                "ashish@gmail.com".equalsIgnoreCase(user.getEmail())) {
            list = regularizationRepository.findByStatusOrderByAppliedAtDesc("PENDING").stream()
                    .filter(r -> !java.util.Objects.equals(r.getEmployee().getId(), user.getId()))
                    .toList();
        } else {
            list = regularizationRepository.findPendingForManagerOrDept(user, user.getDepartment()).stream()
                    .filter(r -> !java.util.Objects.equals(r.getEmployee().getId(), user.getId()))
                    .toList();
        }
        return ResponseEntity.ok(new ApiResponse<>("success", "Pending regularizations loaded", list));
    }

    // 5. Approve Regularization
    @PutMapping("/regularizations/{id}/approve")
    @Transactional
    public ResponseEntity<ApiResponse<String>> approveRegularization(@PathVariable Long id) {
        User manager = getLoggedInUser();
        AttendanceRegularization reg = regularizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Regularization not found with id: " + id));

        reg.setStatus("APPROVED");
        reg.setApprovedBy(manager);
        reg.setProcessedAt(LocalDateTime.now());
        regularizationRepository.save(reg);

        // Update or create Attendance entity record
        Attendance att = attendanceRepository.findByEmployeeAndDate(reg.getEmployee(), reg.getRegularizationDate())
                .orElseGet(() -> Attendance.builder()
                        .employee(reg.getEmployee())
                        .date(reg.getRegularizationDate())
                        .build());

        att.setCheckIn(reg.getRequestedCheckIn());
        att.setCheckOut(reg.getRequestedCheckOut());
        att.setStatus(AttendanceStatus.PRESENT);
        attendanceRepository.save(att);

        return ResponseEntity.ok(new ApiResponse<>("success", "Regularization approved & attendance corrected", "Approved"));
    }

    // 6. Reject Regularization
    @PutMapping("/regularizations/{id}/reject")
    @Transactional
    public ResponseEntity<ApiResponse<String>> rejectRegularization(
            @PathVariable Long id,
            @RequestParam(required = false) String notes) {
        User manager = getLoggedInUser();
        AttendanceRegularization reg = regularizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Regularization not found with id: " + id));

        reg.setStatus("REJECTED");
        reg.setApprovedBy(manager);
        reg.setManagerNotes(notes != null ? notes : "Insufficient documentation or invalid punch justification");
        reg.setProcessedAt(LocalDateTime.now());
        regularizationRepository.save(reg);

        return ResponseEntity.ok(new ApiResponse<>("success", "Regularization rejected", "Rejected"));
    }
}
