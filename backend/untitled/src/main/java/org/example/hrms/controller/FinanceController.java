package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.FinanceDTOs.*;
import org.example.hrms.service.SalaryIncrementService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class FinanceController {

    private final SalaryIncrementService salaryIncrementService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Give Salary Raise & Increment with Effective Date (HR & Admin ONLY)
    @PostMapping("/raise")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<SalaryIncrementDTO> giveSalaryRaise(@RequestBody GiveSalaryRaiseRequest request) {
        SalaryIncrementDTO dto = salaryIncrementService.giveSalaryRaise(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Salary raise applied successfully from effective date!", dto);
    }

    // 2. Get Comprehensive Financial Summary for Logged-In User (EVERYONE)
    @GetMapping("/my-summary")
    public ApiResponse<MyFinanceSummaryDTO> getMyFinanceSummary() {
        MyFinanceSummaryDTO summary = salaryIncrementService.getMyFinanceSummary(getLoggedInEmail());
        return new ApiResponse<>("success", "My Finance summary loaded", summary);
    }

    // 3. Get Salary Hike History for an Employee (HR & Admin)
    @GetMapping("/increments/{employeeId}")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<List<SalaryIncrementDTO>> getEmployeeIncrements(@PathVariable Long employeeId) {
        List<SalaryIncrementDTO> list = salaryIncrementService.getEmployeeIncrements(employeeId);
        return new ApiResponse<>("success", "Salary increment history loaded", list);
    }

    // 4. Get My Hike History (Logged-In User)
    @GetMapping("/my-increments")
    public ApiResponse<List<SalaryIncrementDTO>> getMyIncrements() {
        List<SalaryIncrementDTO> list = salaryIncrementService.getMyIncrements(getLoggedInEmail());
        return new ApiResponse<>("success", "My increment history loaded", list);
    }
}
