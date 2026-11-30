package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.RecruitmentDTOs.*;
import org.example.hrms.model.User;
import org.example.hrms.service.RecruitmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recruitment")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class RecruitmentController {

    private final RecruitmentService recruitmentService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // --- JOB OPENINGS ---
    @GetMapping("/jobs")
    public ApiResponse<List<JobOpeningDTO>> getAllJobOpenings(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String department
    ) {
        return new ApiResponse<>("success", "Jobs retrieved", recruitmentService.getAllJobOpenings(status, department));
    }

    @PostMapping("/jobs")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<JobOpeningDTO> createJobOpening(@RequestBody CreateJobOpeningRequest request) {
        JobOpeningDTO dto = recruitmentService.createJobOpening(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Job opening published successfully: " + dto.getJobCode(), dto);
    }

    @PatchMapping("/jobs/{id}/status")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<JobOpeningDTO> updateJobStatus(@PathVariable Long id, @RequestParam String status) {
        return new ApiResponse<>("success", "Job status updated", recruitmentService.updateJobStatus(id, status));
    }

    // --- CANDIDATES & KANBAN PIPELINE ---
    @GetMapping("/candidates")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<List<CandidateDTO>> getAllCandidates(@RequestParam(required = false) String stage) {
        return new ApiResponse<>("success", "Candidates retrieved", recruitmentService.getAllCandidates(stage));
    }

    @PostMapping("/candidates")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<CandidateDTO> createCandidate(@RequestBody CreateCandidateRequest request) {
        CandidateDTO dto = recruitmentService.createCandidate(request);
        return new ApiResponse<>("success", "Candidate registered in talent pool", dto);
    }

    @PutMapping("/candidates/{id}/stage")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<CandidateDTO> updateCandidateStage(
            @PathVariable Long id,
            @RequestBody UpdateCandidateStageRequest request
    ) {
        CandidateDTO dto = recruitmentService.updateCandidateStage(id, request);
        return new ApiResponse<>("success", "Candidate moved to " + dto.getStage(), dto);
    }

    // 1-Click Hire & Onboard
    @PostMapping("/candidates/{id}/hire")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<User> hireAndOnboardCandidate(@PathVariable Long id) {
        User user = recruitmentService.hireAndOnboardCandidate(id, getLoggedInEmail());
        return new ApiResponse<>("success", "Candidate hired and successfully onboarded as " + user.getEmployeeCode(), user);
    }
}
