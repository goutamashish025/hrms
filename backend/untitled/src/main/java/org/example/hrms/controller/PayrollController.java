package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.PayrollDTOs;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.PayrollService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class PayrollController {

    private final PayrollService payrollService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user not found: " + email));
    }

    // 1. Process Monthly Payroll (HR & ADMIN ONLY)
    @PostMapping("/process")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<PayrollDTOs.PayrollSummaryDTO> processPayroll(
            @RequestBody PayrollDTOs.ProcessPayrollRequest request
    ) {
        PayrollDTOs.PayrollSummaryDTO summary = payrollService.processMonthlyPayroll(
                request.getMonth(), request.getYear(), request.getNotes()
        );
        return new ApiResponse<>("success", "Monthly payroll processed successfully", summary);
    }

    // 2. Get Monthly Summary (HR & ADMIN ONLY)
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<PayrollDTOs.PayrollSummaryDTO> getSummary(
            @RequestParam int month,
            @RequestParam int year
    ) {
        PayrollDTOs.PayrollSummaryDTO summary = payrollService.getMonthlySummary(month, year);
        return new ApiResponse<>("success", "Payroll summary retrieved", summary);
    }

    // 3. Mark Month as Paid / Disbursed (HR & ADMIN ONLY)
    @PatchMapping("/mark-paid")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<PayrollDTOs.PayrollSummaryDTO> markPaid(
            @RequestParam int month,
            @RequestParam int year
    ) {
        PayrollDTOs.PayrollSummaryDTO summary = payrollService.markMonthAsPaid(month, year);
        return new ApiResponse<>("success", "Payroll marked as Paid/Disbursed", summary);
    }

    // 4. Get My Payslips (All Authenticated Employees)
    @GetMapping("/my-payslips")
    public ApiResponse<List<PayrollDTOs.PayrollResponseDTO>> getMyPayslips() {
        User user = getLoggedInUser();
        List<PayrollDTOs.PayrollResponseDTO> payslips = payrollService.getMyPayslips(user);
        return new ApiResponse<>("success", "My payslips retrieved", payslips);
    }

    // 5. Get Individual Payslip Details (Employee owner OR HR/Admin)
    @GetMapping("/{id}")
    public ApiResponse<PayrollDTOs.PayrollResponseDTO> getPayslip(@PathVariable Long id) {
        User user = getLoggedInUser();
        PayrollDTOs.PayrollResponseDTO payslip = payrollService.getPayslipById(id, user);
        return new ApiResponse<>("success", "Payslip retrieved", payslip);
    }
}
