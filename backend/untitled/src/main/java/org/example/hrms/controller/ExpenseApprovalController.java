package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.ExpenseApprovalDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.ExpenseApprovalService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses/multi-tier")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ExpenseApprovalController {

    private final ExpenseApprovalService expenseApprovalService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @GetMapping("/claims")
    public ResponseEntity<ApiResponse<List<MultiTierExpenseItemDTO>>> getClaims(
            @RequestParam(defaultValue = "ALL") String stage) {
        List<MultiTierExpenseItemDTO> list = expenseApprovalService.getClaimsForReview(stage);
        return ResponseEntity.ok(new ApiResponse<>("success", "Claims loaded", list));
    }

    @PostMapping("/claims/{id}/process")
    public ResponseEntity<ApiResponse<MultiTierExpenseItemDTO>> processApproval(
            @PathVariable Long id,
            @RequestBody ProcessApprovalRequestDTO dto) {
        User user = getLoggedInUser();
        MultiTierExpenseItemDTO res = expenseApprovalService.processApproval(id, user, dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Approval stage processed", res));
    }

    @PostMapping("/batch-disburse")
    public ResponseEntity<ApiResponse<Integer>> batchDisburse(@RequestBody BatchReimburseRequestDTO dto) {
        int count = expenseApprovalService.batchDisburseToPayroll(dto);
        return ResponseEntity.ok(new ApiResponse<>("success", count + " approved claims disbursed to payroll", count));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<ExpenseSummaryStatsDTO>> getStats() {
        ExpenseSummaryStatsDTO stats = expenseApprovalService.getApprovalStats();
        return ResponseEntity.ok(new ApiResponse<>("success", "Stats loaded", stats));
    }
}
