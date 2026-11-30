package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.CompensationDTOs.*;
import org.example.hrms.service.CompensationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compensation")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CompensationController {

    private final CompensationService compensationService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Get Salary Grade Bands (HR/Admin/Managers)
    @GetMapping("/grades")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<List<SalaryGradeDTO>> getSalaryGrades() {
        List<SalaryGradeDTO> grades = compensationService.getSalaryGrades();
        return new ApiResponse<>("success", "Salary grade bands retrieved", grades);
    }

    // 2. Get Compa-Ratio Pay Equity Matrix (HR/Admin/Managers)
    @GetMapping("/compa-matrix")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<List<CompaRatioEmployeeDTO>> getCompaRatioMatrix(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String equityStatus) {
        List<CompaRatioEmployeeDTO> matrix = compensationService.getCompaRatioMatrix(department, equityStatus);
        return new ApiResponse<>("success", "Compa-ratio pay equity matrix computed", matrix);
    }

    // 3. Merit Increment Cycle Planning (HR/Admin)
    @GetMapping("/merit-cycle")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<MeritCycleDTO> getMeritCycle(@RequestParam(required = false) String department) {
        MeritCycleDTO cycle = compensationService.getMeritCycle(department);
        return new ApiResponse<>("success", "Merit increment pool cycle retrieved", cycle);
    }

    // 4. Allocate Merit Hike (HR/Admin/Managers)
    @PostMapping("/allocate-hike")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<CompaRatioEmployeeDTO> allocateHike(@RequestBody AllocateHikeRequest request) {
        CompaRatioEmployeeDTO updated = compensationService.allocateHike(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Salary increment applied successfully", updated);
    }
}
