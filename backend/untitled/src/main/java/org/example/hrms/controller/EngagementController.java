package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.EngagementDTOs.*;
import org.example.hrms.service.EngagementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/engagement")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EngagementController {

    private final EngagementService engagementService;

    // 1. Get Active Pulse Surveys (All employees)
    @GetMapping("/surveys")
    public ApiResponse<List<PulseSurveyDTO>> getActiveSurveys() {
        List<PulseSurveyDTO> list = engagementService.getActiveSurveys();
        return new ApiResponse<>("success", "Active surveys retrieved", list);
    }

    // 2. Submit Anonymous Survey Response (All employees)
    @PostMapping("/surveys/submit")
    public ApiResponse<Void> submitResponse(@RequestBody SubmitSurveyRequest request) {
        engagementService.submitResponse(request);
        return new ApiResponse<>("success", "Anonymous feedback submitted successfully", null);
    }

    // 3. Get eNPS Score & Sentiment Heatmap (All employees & HR)
    @GetMapping("/enps-analytics")
    public ApiResponse<EnpsAnalyticsDTO> getEnpsAnalytics() {
        EnpsAnalyticsDTO analytics = engagementService.getEnpsAnalytics();
        return new ApiResponse<>("success", "eNPS and sentiment analytics computed", analytics);
    }
}
