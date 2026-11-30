package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.Review360DTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.PerformanceReview360Service;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews-360")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class PerformanceReview360Controller {

    private final PerformanceReview360Service reviewService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<List<Review360ItemDTO>>> initiateCycle(@RequestBody InitiateCycleDTO dto) {
        List<Review360ItemDTO> res = reviewService.initiateReviewCycle(dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "360 review cycle initiated", res));
    }

    @GetMapping("/my-pending-reviews")
    public ResponseEntity<ApiResponse<List<Review360ItemDTO>>> getMyPendingReviews() {
        User user = getLoggedInUser();
        List<Review360ItemDTO> list = reviewService.getPendingReviewsForUser(user);
        return ResponseEntity.ok(new ApiResponse<>("success", "Pending reviews retrieved", list));
    }

    @PostMapping("/submit-feedback")
    public ResponseEntity<ApiResponse<Review360ItemDTO>> submitFeedback(@RequestBody SubmitFeedbackDTO dto) {
        User user = getLoggedInUser();
        Review360ItemDTO res = reviewService.submitFeedback(dto, user);
        return ResponseEntity.ok(new ApiResponse<>("success", "360 feedback submitted successfully", res));
    }

    @GetMapping("/employee/{employeeId}/radar")
    public ResponseEntity<ApiResponse<CompetencyRadarSummaryDTO>> getRadar(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "Q4 2026 Enterprise 360") String cycle) {
        CompetencyRadarSummaryDTO radar = reviewService.getCompetencyRadar(employeeId, cycle);
        return ResponseEntity.ok(new ApiResponse<>("success", "Competency radar retrieved", radar));
    }

    @GetMapping("/employee/{employeeId}/all")
    public ResponseEntity<ApiResponse<List<Review360ItemDTO>>> getEmployeeReviews(@PathVariable Long employeeId) {
        List<Review360ItemDTO> list = reviewService.getReviewsAboutEmployee(employeeId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Reviews list retrieved", list));
    }
}
