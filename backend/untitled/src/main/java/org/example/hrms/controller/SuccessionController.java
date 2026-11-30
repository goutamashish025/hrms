package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.SuccessionDTOs.*;
import org.example.hrms.service.SuccessionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/succession")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SuccessionController {

    private final SuccessionService successionService;

    // 1. Get All Succession Plans & Talent Benches (HR, Admin, Leadership)
    @GetMapping("/plans")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<List<SuccessionPlanDTO>> getAllPlans() {
        List<SuccessionPlanDTO> list = successionService.getAllPlans();
        return new ApiResponse<>("success", "Succession benches retrieved", list);
    }

    // 2. Create Critical Role Succession Plan (HR & Admin)
    @PostMapping("/plans")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<SuccessionPlanDTO> createPlan(@RequestBody CreateSuccessionPlanRequest request) {
        SuccessionPlanDTO plan = successionService.createPlan(request);
        return new ApiResponse<>("success", "Critical role succession plan created", plan);
    }

    // 3. Add Successor to Bench (HR & Admin)
    @PostMapping("/add-successor")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<SuccessionPlanDTO> addSuccessor(@RequestBody AddSuccessorRequest request) {
        SuccessionPlanDTO plan = successionService.addSuccessor(request);
        return new ApiResponse<>("success", "Successor candidate attached to bench", plan);
    }
}
