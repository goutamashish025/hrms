package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ExpenseApprovalDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.ExpenseClaim;
import org.example.hrms.model.User;
import org.example.hrms.repository.ExpenseClaimRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseApprovalService {

    private final ExpenseClaimRepository expenseClaimRepository;

    @Transactional(readOnly = true)
    public List<MultiTierExpenseItemDTO> getClaimsForReview(String stageFilter) {
        List<ExpenseClaim> list;
        if ("STAGE1_MANAGER".equalsIgnoreCase(stageFilter)) {
            list = expenseClaimRepository.findByStatusOrderByCreatedAtDesc("PENDING_MANAGER");
        } else if ("STAGE2_FINANCE".equalsIgnoreCase(stageFilter)) {
            list = expenseClaimRepository.findByStatusOrderByCreatedAtDesc("PENDING_FINANCE");
        } else if ("APPROVED".equalsIgnoreCase(stageFilter)) {
            list = expenseClaimRepository.findByStatusOrderByCreatedAtDesc("APPROVED");
        } else {
            list = expenseClaimRepository.findAll().stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .collect(Collectors.toList());
        }

        return list.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public MultiTierExpenseItemDTO processApproval(Long claimId, User actor, ProcessApprovalRequestDTO dto) {
        ExpenseClaim claim = expenseClaimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense claim not found"));

        if ("REJECT".equalsIgnoreCase(dto.getAction())) {
            claim.setStatus("REJECTED");
            if ("FINANCE".equalsIgnoreCase(dto.getApprovalRole())) {
                claim.setFinanceApprovalNotes(dto.getNotes());
            } else {
                claim.setManagerApprovalNotes(dto.getNotes());
            }
        } else { // APPROVE
            if ("MANAGER".equalsIgnoreCase(dto.getApprovalRole())) {
                claim.setManagerApprovalNotes(dto.getNotes());
                // If amount > 25,000 INR, escalate to Stage 2 (Finance)
                if (claim.getAmount() > 25000.0) {
                    claim.setStatus("PENDING_FINANCE");
                } else {
                    claim.setStatus("APPROVED");
                }
            } else { // FINANCE
                claim.setFinanceApprovalNotes(dto.getNotes());
                claim.setStatus("APPROVED");
            }
        }

        claim.setUpdatedAt(LocalDateTime.now());
        return toDTO(expenseClaimRepository.save(claim));
    }

    @Transactional
    public int batchDisburseToPayroll(BatchReimburseRequestDTO dto) {
        List<ExpenseClaim> approvedClaims = expenseClaimRepository.findByStatusOrderByCreatedAtDesc("APPROVED");
        int count = 0;
        for (ExpenseClaim c : approvedClaims) {
            c.setStatus("DISBURSED");
            c.setPayrollMonth(dto.getPayrollMonth());
            c.setPayrollYear(dto.getPayrollYear());
            c.setUpdatedAt(LocalDateTime.now());
            expenseClaimRepository.save(c);
            count++;
        }
        return count;
    }

    @Transactional(readOnly = true)
    public ExpenseSummaryStatsDTO getApprovalStats() {
        List<ExpenseClaim> all = expenseClaimRepository.findAll();

        double pendingMgr = all.stream()
                .filter(c -> "PENDING_MANAGER".equals(c.getStatus()))
                .mapToDouble(ExpenseClaim::getAmount).sum();

        double pendingFin = all.stream()
                .filter(c -> "PENDING_FINANCE".equals(c.getStatus()))
                .mapToDouble(ExpenseClaim::getAmount).sum();

        double approvedPay = all.stream()
                .filter(c -> "APPROVED".equals(c.getStatus()))
                .mapToDouble(ExpenseClaim::getAmount).sum();

        double disbursed = all.stream()
                .filter(c -> "DISBURSED".equals(c.getStatus()))
                .mapToDouble(ExpenseClaim::getAmount).sum();

        long pendingTotal = all.stream()
                .filter(c -> "PENDING_MANAGER".equals(c.getStatus()) || "PENDING_FINANCE".equals(c.getStatus()))
                .count();

        return ExpenseSummaryStatsDTO.builder()
                .totalPendingManager(pendingMgr)
                .totalPendingFinance(pendingFin)
                .totalApprovedForPayroll(approvedPay)
                .totalDisbursedYtd(disbursed)
                .pendingCount((int) pendingTotal)
                .build();
    }

    private MultiTierExpenseItemDTO toDTO(ExpenseClaim c) {
        double gross = c.getAmount();
        double gst = Math.round((gross * 0.18) * 100.0) / 100.0;
        double net = Math.round((gross - gst) * 100.0) / 100.0;

        String stage = "Stage 1: Line Manager";
        if ("PENDING_FINANCE".equals(c.getStatus())) stage = "Stage 2: Finance Director";
        else if ("APPROVED".equals(c.getStatus())) stage = "Approved for Payroll";
        else if ("DISBURSED".equals(c.getStatus())) stage = "Disbursed via Payroll";
        else if ("REJECTED".equals(c.getStatus())) stage = "Rejected";

        return MultiTierExpenseItemDTO.builder()
                .id(c.getId())
                .employeeId(c.getEmployee().getId())
                .employeeName(c.getEmployee().getFirstName() + " " + c.getEmployee().getLastName())
                .employeeCode(c.getEmployee().getEmployeeCode())
                .department(c.getEmployee().getDepartment())
                .title(c.getTitle())
                .category(c.getCategory())
                .grossAmount(gross)
                .gstAmount(gst)
                .netAmount(net)
                .expenseDate(c.getExpenseDate())
                .description(c.getDescription())
                .receiptFileName(c.getReceiptFileName())
                .status(c.getStatus())
                .currentApprovalStage(stage)
                .managerNotes(c.getManagerApprovalNotes())
                .financeNotes(c.getFinanceApprovalNotes())
                .payrollMonth(c.getPayrollMonth())
                .payrollYear(c.getPayrollYear())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
