package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.Team360DTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.TeamHubService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/team-hub")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class TeamHubController {

    private final TeamHubService teamHubService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<TeamHubOverviewDTO>> getOverview() {
        User manager = getLoggedInUser();
        TeamHubOverviewDTO overview = teamHubService.getHubOverview(manager);
        return ResponseEntity.ok(new ApiResponse<>("success", "Team overview loaded", overview));
    }

    @GetMapping("/attendance")
    public ResponseEntity<ApiResponse<List<TeamAttendanceLogDTO>>> getAttendance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User manager = getLoggedInUser();
        List<TeamAttendanceLogDTO> attendance = teamHubService.getTeamAttendance(manager, date);
        return ResponseEntity.ok(new ApiResponse<>("success", "Team attendance loaded", attendance));
    }

    @GetMapping("/leaves")
    public ResponseEntity<ApiResponse<List<TeamLeaveRecordDTO>>> getLeaves(
            @RequestParam(defaultValue = "ALL") String status) {
        User manager = getLoggedInUser();
        List<TeamLeaveRecordDTO> leaves = teamHubService.getTeamLeaves(manager, status);
        return ResponseEntity.ok(new ApiResponse<>("success", "Team leaves loaded", leaves));
    }

    @GetMapping("/wfh")
    public ResponseEntity<ApiResponse<List<TeamWfhRecordDTO>>> getWfh(
            @RequestParam(defaultValue = "ALL") String status) {
        User manager = getLoggedInUser();
        List<TeamWfhRecordDTO> wfh = teamHubService.getTeamWfh(manager, status);
        return ResponseEntity.ok(new ApiResponse<>("success", "Team WFH requests loaded", wfh));
    }

    @PostMapping("/leaves/{id}/action")
    public ResponseEntity<ApiResponse<String>> actionLeave(
            @PathVariable Long id,
            @RequestBody ActionApprovalRequestDTO req) {
        User manager = getLoggedInUser();
        teamHubService.actionLeave(id, manager, req.getAction(), req.getRemarks());
        return ResponseEntity.ok(new ApiResponse<>("success", "Leave request " + req.getAction().toLowerCase() + "d successfully", null));
    }

    @PostMapping("/wfh/{id}/action")
    public ResponseEntity<ApiResponse<String>> actionWfh(
            @PathVariable Long id,
            @RequestBody ActionApprovalRequestDTO req) {
        User manager = getLoggedInUser();
        teamHubService.actionWfh(id, manager, req.getAction(), req.getRemarks());
        return ResponseEntity.ok(new ApiResponse<>("success", "WFH request " + req.getAction().toLowerCase() + "d successfully", null));
    }
}
