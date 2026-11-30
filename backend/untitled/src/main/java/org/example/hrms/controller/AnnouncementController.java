package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.AnalyticsDTOs.*;
import org.example.hrms.service.AnalyticsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AnnouncementController {

    private final AnalyticsService analyticsService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Get all active announcements (All employees)
    @GetMapping
    public ApiResponse<List<AnnouncementDTO>> getAllAnnouncements() {
        return new ApiResponse<>("success", "Announcements retrieved", analyticsService.getAllAnnouncements());
    }

    // 2. Publish new announcement (HR & ADMIN ONLY)
    @PostMapping
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<AnnouncementDTO> createAnnouncement(@RequestBody CreateAnnouncementRequest request) {
        AnnouncementDTO dto = analyticsService.createAnnouncement(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Announcement published successfully", dto);
    }

    // 3. Delete announcement (HR & ADMIN ONLY)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<Void> deleteAnnouncement(@PathVariable Long id) {
        analyticsService.deleteAnnouncement(id);
        return new ApiResponse<>("success", "Announcement deleted", null);
    }
}
