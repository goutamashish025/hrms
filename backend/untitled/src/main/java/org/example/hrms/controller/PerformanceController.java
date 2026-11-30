package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.PerformanceDTOs.*;
import org.example.hrms.service.PerformanceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/performance")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class PerformanceController {

    private final PerformanceService performanceService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // --- GOALS & OKRs ---
    @GetMapping("/goals/my")
    public ApiResponse<List<GoalDTO>> getMyGoals() {
        return new ApiResponse<>("success", "Goals retrieved", performanceService.getMyGoals(getLoggedInEmail()));
    }

    @GetMapping("/goals/all")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<List<GoalDTO>> getAllGoals() {
        return new ApiResponse<>("success", "All goals retrieved", performanceService.getAllGoals());
    }

    @PostMapping("/goals")
    public ApiResponse<GoalDTO> createGoal(@RequestBody CreateGoalRequest request) {
        GoalDTO dto = performanceService.createGoal(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Goal created successfully", dto);
    }

    @PutMapping("/goals/{id}/progress")
    public ApiResponse<GoalDTO> updateGoalProgress(@PathVariable Long id, @RequestBody UpdateGoalProgressRequest request) {
        GoalDTO dto = performanceService.updateGoalProgress(id, request);
        return new ApiResponse<>("success", "Goal progress updated", dto);
    }

    @DeleteMapping("/goals/{id}")
    public ApiResponse<Void> deleteGoal(@PathVariable Long id) {
        performanceService.deleteGoal(id);
        return new ApiResponse<>("success", "Goal deleted", null);
    }

    // --- APPRAISALS ---
    @GetMapping("/appraisals/my")
    public ApiResponse<AppraisalReviewDTO> getMyActiveAppraisal(@RequestParam(defaultValue = "2026") int year) {
        return new ApiResponse<>("success", "Appraisal retrieved", performanceService.getMyActiveAppraisal(getLoggedInEmail(), year));
    }

    @GetMapping("/appraisals/all")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<List<AppraisalReviewDTO>> getAllAppraisals(@RequestParam(defaultValue = "2026") int year) {
        return new ApiResponse<>("success", "Appraisals retrieved", performanceService.getAllAppraisals(year));
    }

    @PostMapping("/appraisals/{id}/self-review")
    public ApiResponse<AppraisalReviewDTO> submitSelfReview(@PathVariable Long id, @RequestBody SubmitSelfReviewRequest request) {
        AppraisalReviewDTO dto = performanceService.submitSelfReview(id, request, getLoggedInEmail());
        return new ApiResponse<>("success", "Self appraisal submitted successfully", dto);
    }

    @PostMapping("/appraisals/{id}/evaluate")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<AppraisalReviewDTO> evaluateAppraisal(@PathVariable Long id, @RequestBody ManagerAppraisalEvaluationRequest request) {
        AppraisalReviewDTO dto = performanceService.evaluateAppraisal(id, request, getLoggedInEmail());
        return new ApiResponse<>("success", "Appraisal evaluation completed", dto);
    }
}
