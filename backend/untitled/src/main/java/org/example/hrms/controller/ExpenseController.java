package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.ExpenseDTOs.*;
import org.example.hrms.service.ExpenseService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ExpenseController {

    private final ExpenseService expenseService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Submit Expense Claim (Any employee)
    @PostMapping
    public ApiResponse<ExpenseClaimDTO> submitClaim(@RequestBody CreateExpenseClaimRequest request) {
        ExpenseClaimDTO claim = expenseService.submitClaim(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Expense claim submitted successfully", claim);
    }

    // 2. Get My Expense Claims
    @GetMapping("/my")
    public ApiResponse<List<ExpenseClaimDTO>> getMyClaims() {
        List<ExpenseClaimDTO> claims = expenseService.getMyClaims(getLoggedInEmail());
        return new ApiResponse<>("success", "Employee claims retrieved", claims);
    }

    // 3. Manager Approval Queue
    @GetMapping("/manager-queue")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','HR_MANAGER')")
    public ApiResponse<List<ExpenseClaimDTO>> getManagerQueue() {
        List<ExpenseClaimDTO> queue = expenseService.getManagerQueue(getLoggedInEmail());
        return new ApiResponse<>("success", "Manager pending queue retrieved", queue);
    }

    // 4. Finance Approval Queue (HR/Admin/Finance)
    @GetMapping("/finance-queue")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<List<ExpenseClaimDTO>> getFinanceQueue() {
        List<ExpenseClaimDTO> queue = expenseService.getFinanceQueue();
        return new ApiResponse<>("success", "Finance clearance queue retrieved", queue);
    }

    // 5. Manager Approve
    @PutMapping("/{id}/manager-approve")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','HR_MANAGER')")
    public ApiResponse<ExpenseClaimDTO> approveByManager(@PathVariable Long id, @RequestBody(required = false) ApproveExpenseRequest request) {
        ExpenseClaimDTO claim = expenseService.approveByManager(id, request, getLoggedInEmail());
        return new ApiResponse<>("success", "Expense claim approved by manager", claim);
    }

    // 6. Finance Approve (Routes to payroll)
    @PutMapping("/{id}/finance-approve")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<ExpenseClaimDTO> approveByFinance(@PathVariable Long id, @RequestBody(required = false) ApproveExpenseRequest request) {
        ExpenseClaimDTO claim = expenseService.approveByFinance(id, request, getLoggedInEmail());
        return new ApiResponse<>("success", "Expense claim cleared for payroll disbursement", claim);
    }

    // 7. Reject Claim
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','HR_MANAGER')")
    public ApiResponse<ExpenseClaimDTO> rejectClaim(@PathVariable Long id, @RequestBody(required = false) RejectExpenseRequest request) {
        ExpenseClaimDTO claim = expenseService.rejectClaim(id, request, getLoggedInEmail());
        return new ApiResponse<>("success", "Expense claim rejected", claim);
    }
}
