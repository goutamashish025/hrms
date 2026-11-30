package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.GeofenceDTOs.*;
import org.example.hrms.service.GeofenceAttendanceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/geofence")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class GeofenceController {

    private final GeofenceAttendanceService geofenceService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Get All Office Branches & Geofence Coordinates (All employees)
    @GetMapping("/branches")
    public ApiResponse<List<OfficeBranchDTO>> getAllBranches() {
        List<OfficeBranchDTO> list = geofenceService.getAllBranches();
        return new ApiResponse<>("success", "Office branches retrieved", list);
    }

    // 2. Punch Attendance with GPS Validation (All employees)
    @PostMapping("/punch")
    public ApiResponse<PunchRecordDTO> punch(@RequestBody GeofenceCheckInRequest request) {
        PunchRecordDTO record = geofenceService.punchAttendance(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Punch processed: " + (record.isWithinGeofence() ? "Within Geofence" : "Outside Geofence Warning"), record);
    }

    // 3. Get My Punch History (All employees)
    @GetMapping("/my-punches")
    public ApiResponse<List<PunchRecordDTO>> getMyPunches() {
        List<PunchRecordDTO> list = geofenceService.getMyPunchHistory(getLoggedInEmail());
        return new ApiResponse<>("success", "Punch history retrieved", list);
    }

    // 4. Get Organization Punch Logs (HR & Admin)
    @GetMapping("/all-punches")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<List<PunchRecordDTO>> getAllPunches() {
        List<PunchRecordDTO> list = geofenceService.getAllPunchHistory();
        return new ApiResponse<>("success", "All punch logs retrieved", list);
    }
}
