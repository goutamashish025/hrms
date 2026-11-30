package org.example.hrms.controller;

import jakarta.annotation.PostConstruct;
import lombok.*;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.AppNotification;
import org.example.hrms.model.User;
import org.example.hrms.repository.AppNotificationRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/celebrations")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CelebrationController {

    private final UserRepository userRepository;
    private final AppNotificationRepository notificationRepository;

    @PostConstruct
    @Transactional
    public void seedCelebrationDates() {
        LocalDate today = LocalDate.now();
        List<User> users = userRepository.findAll();
        boolean updated = false;

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getDateOfBirth() == null) {
                // Stagger birthdays across the current month and upcoming weeks
                int offsetDays = (i * 4) % 28;
                LocalDate bday = today.plusDays(offsetDays).minusYears(26 + (i % 8));
                u.setDateOfBirth(bday);
                updated = true;
            }
            if (u.getDateOfJoining() == null) {
                // Stagger work anniversaries
                int offsetDays = ((i + 1) * 5) % 28;
                int yearsAgo = 1 + (i % 5);
                LocalDate joinDate = today.plusDays(offsetDays).minusYears(yearsAgo);
                u.setDateOfJoining(joinDate);
                updated = true;
            }
        }
        if (updated) {
            userRepository.saveAll(users);
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CelebrationItemDTO {
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String department;
        private String designation;
        private String avatarUrl;
        private String celebrationType; // "BIRTHDAY" | "ANNIVERSARY"
        private LocalDate eventDate;
        private long daysUntil;
        private String dateDisplay;
        private String milestoneText;
        private String badge;
        @com.fasterxml.jackson.annotation.JsonProperty("isToday")
        private boolean isToday;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WishRequestDTO {
        private Long targetUserId;
        private String wishType; // "BIRTHDAY" | "ANNIVERSARY"
        private String message;
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<Map<String, List<CelebrationItemDTO>>>> getUpcomingCelebrations() {
        LocalDate today = LocalDate.now();
        List<User> allUsers = userRepository.findAll();

        List<CelebrationItemDTO> birthdays = new ArrayList<>();
        List<CelebrationItemDTO> anniversaries = new ArrayList<>();

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM dd");

        for (User u : allUsers) {
            String fullName = ((u.getFirstName() != null ? u.getFirstName() : "") + " " +
                    (u.getLastName() != null ? u.getLastName() : "")).trim();
            if (fullName.isBlank()) fullName = u.getEmail();

            String avatar = "https://ui-avatars.com/api/?name=" +
                    URLEncoder.encode(fullName, StandardCharsets.UTF_8) + "&background=6366f1&color=fff";

            // 1. Birthdays
            if (u.getDateOfBirth() != null) {
                LocalDate thisYearBday = u.getDateOfBirth().withYear(today.getYear());
                if (thisYearBday.isBefore(today)) {
                    thisYearBday = thisYearBday.plusYears(1);
                }
                long daysUntil = ChronoUnit.DAYS.between(today, thisYearBday);
                if (daysUntil <= 30) {
                    boolean isToday = daysUntil == 0;
                    String dateDisplay = isToday ? "Today! 🎂" : (daysUntil == 1 ? "Tomorrow 🎈" : "In " + daysUntil + " days (" + thisYearBday.format(dateFmt) + ")");
                    birthdays.add(CelebrationItemDTO.builder()
                            .employeeId(u.getId())
                            .employeeName(fullName)
                            .employeeCode(u.getEmployeeCode())
                            .department(u.getDepartment())
                            .designation(u.getDesignation())
                            .avatarUrl(avatar)
                            .celebrationType("BIRTHDAY")
                            .eventDate(thisYearBday)
                            .daysUntil(daysUntil)
                            .dateDisplay(dateDisplay)
                            .milestoneText("Birthday Celebration")
                            .badge(isToday ? "Today! 🎉" : "Upcoming")
                            .isToday(isToday)
                            .build());
                }
            }

            // 2. Work Anniversaries
            if (u.getDateOfJoining() != null && u.getDateOfJoining().getYear() < today.getYear()) {
                LocalDate thisYearAnniv = u.getDateOfJoining().withYear(today.getYear());
                if (thisYearAnniv.isBefore(today)) {
                    thisYearAnniv = thisYearAnniv.plusYears(1);
                }
                long daysUntil = ChronoUnit.DAYS.between(today, thisYearAnniv);
                int yearsCompleted = thisYearAnniv.getYear() - u.getDateOfJoining().getYear();

                if (daysUntil <= 30 && yearsCompleted > 0) {
                    boolean isToday = daysUntil == 0;
                    String milestone = "Completing " + yearsCompleted + (yearsCompleted == 1 ? " Year" : " Years") + " with us";
                    String dateDisplay = isToday ? "Today! 🎊" : (daysUntil == 1 ? "Tomorrow 🚀" : "In " + daysUntil + " days (" + thisYearAnniv.format(dateFmt) + ")");

                    anniversaries.add(CelebrationItemDTO.builder()
                            .employeeId(u.getId())
                            .employeeName(fullName)
                            .employeeCode(u.getEmployeeCode())
                            .department(u.getDepartment())
                            .designation(u.getDesignation())
                            .avatarUrl(avatar)
                            .celebrationType("ANNIVERSARY")
                            .eventDate(thisYearAnniv)
                            .daysUntil(daysUntil)
                            .dateDisplay(dateDisplay)
                            .milestoneText(milestone)
                            .badge(isToday ? "Today! 🎊" : yearsCompleted + " Yrs Milestone")
                            .isToday(isToday)
                            .build());
                }
            }
        }

        // Sort by closest upcoming
        birthdays.sort(Comparator.comparingLong(CelebrationItemDTO::getDaysUntil));
        anniversaries.sort(Comparator.comparingLong(CelebrationItemDTO::getDaysUntil));

        Map<String, List<CelebrationItemDTO>> response = new HashMap<>();
        response.put("birthdays", birthdays);
        response.put("anniversaries", anniversaries);

        return ResponseEntity.ok(new ApiResponse<>("success", "Celebrations loaded", response));
    }

    @PostMapping("/wish")
    @Transactional
    public ResponseEntity<ApiResponse<String>> sendWish(@RequestBody WishRequestDTO request) {
        String senderEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));

        User recipient = userRepository.findById(request.getTargetUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Target employee not found"));

        String senderName = ((sender.getFirstName() != null ? sender.getFirstName() : "") + " " +
                (sender.getLastName() != null ? sender.getLastName() : "")).trim();

        String wishType = request.getWishType() != null ? request.getWishType().toUpperCase() : "BIRTHDAY";
        boolean isBirthday = wishType.contains("BIRTHDAY");

        LocalDate today = LocalDate.now();
        if (isBirthday) {
            if (recipient.getDateOfBirth() != null &&
                    (recipient.getDateOfBirth().getMonth() != today.getMonth() || recipient.getDateOfBirth().getDayOfMonth() != today.getDayOfMonth())) {
                return ResponseEntity.badRequest().body(new ApiResponse<>("error", "Birthday wishes can only be sent on the employee's actual birthday today.", null));
            }
        } else {
            if (recipient.getDateOfJoining() != null &&
                    (recipient.getDateOfJoining().getMonth() != today.getMonth() || recipient.getDateOfJoining().getDayOfMonth() != today.getDayOfMonth())) {
                return ResponseEntity.badRequest().body(new ApiResponse<>("error", "Anniversary congratulations can only be sent on the employee's actual work anniversary today.", null));
            }
        }

        String title = isBirthday
                ? "🎂 Birthday Wish from " + senderName
                : "🎊 Anniversary Congratulations from " + senderName;

        String message = request.getMessage() != null && !request.getMessage().isBlank()
                ? request.getMessage()
                : (isBirthday ? "Wishing you a very happy birthday filled with joy and success! 🎂🎈" : "Congratulations on your work anniversary! Thank you for your amazing contributions! 🚀🎉");

        AppNotification notification = AppNotification.builder()
                .recipient(recipient)
                .title(title)
                .message(message)
                .type("CELEBRATION")
                .linkUrl("/dashboard")
                .read(false)
                .build();

        notificationRepository.save(notification);

        String confirmation = isBirthday
                ? "Your birthday wish has been delivered to " + recipient.getFirstName() + "! 🎂🎉"
                : "Your anniversary congratulations have been sent to " + recipient.getFirstName() + "! 🎊✨";

        return ResponseEntity.ok(new ApiResponse<>("success", confirmation, confirmation));
    }
}
