package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.AtsPipelineDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.AtsPipelineService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ats-pipeline")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AtsPipelineController {

    private final AtsPipelineService atsPipelineService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @GetMapping("/candidates")
    public ResponseEntity<ApiResponse<List<PipelineCandidateDTO>>> getPipeline(
            @RequestParam(required = false) Long openingId) {
        List<PipelineCandidateDTO> list = atsPipelineService.getPipeline(openingId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Pipeline candidates loaded", list));
    }

    @PostMapping("/scorecard")
    public ResponseEntity<ApiResponse<PipelineCandidateDTO>> submitScorecard(@RequestBody SubmitScorecardRequestDTO dto) {
        User user = getLoggedInUser();
        PipelineCandidateDTO res = atsPipelineService.submitScorecard(dto, user);
        return ResponseEntity.ok(new ApiResponse<>("success", "Interviewer scorecard submitted", res));
    }

    @PostMapping("/{interviewId}/advance")
    public ResponseEntity<ApiResponse<PipelineCandidateDTO>> advanceStage(
            @PathVariable Long interviewId,
            @RequestParam String nextStage) {
        PipelineCandidateDTO res = atsPipelineService.advanceStage(interviewId, nextStage);
        return ResponseEntity.ok(new ApiResponse<>("success", "Candidate advanced to " + nextStage, res));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<PipelineSummaryDTO>> getSummary() {
        PipelineSummaryDTO summary = atsPipelineService.getPipelineSummary();
        return ResponseEntity.ok(new ApiResponse<>("success", "Pipeline summary loaded", summary));
    }
}
