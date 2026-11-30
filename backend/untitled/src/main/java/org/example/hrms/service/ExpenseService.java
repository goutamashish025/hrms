package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.ExpenseDTOs.*;
import org.example.hrms.model.ExpenseClaim;
import org.example.hrms.model.User;
import org.example.hrms.repository.ExpenseClaimRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseService {

    private final ExpenseClaimRepository expenseClaimRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public ExpenseClaimDTO submitClaim(CreateExpenseClaimRequest req, String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeEmail));

        ExpenseClaim claim = ExpenseClaim.builder()
                .employee(employee)
                .title(req.getTitle())
                .category(req.getCategory())
                .amount(req.getAmount())
                .expenseDate(req.getExpenseDate() != null ? req.getExpenseDate() : LocalDate.now())
                .description(req.getDescription())
                .receiptFileName(req.getReceiptFileName() != null ? req.getReceiptFileName() : "receipt_" + System.currentTimeMillis() + ".pdf")
                .receiptUrl("/uploads/receipts/" + (req.getReceiptFileName() != null ? req.getReceiptFileName() : "invoice.pdf"))
                .status("PENDING_MANAGER")
                .build();

        claim = expenseClaimRepository.save(claim);

        // Notify Manager if present
        if (employee.getManager() != null) {
            notificationService.notify(
                    employee.getManager(),
                    "New Expense Claim Submitted",
                    employee.getFirstName() + " " + employee.getLastName() + " submitted a claim of ₹" + req.getAmount() + " for " + req.getTitle(),
                    "EXPENSE",
                    "/expenses"
            );
        }

        return mapToDTO(claim);
    }

    public List<ExpenseClaimDTO> getMyClaims(String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeEmail));
        return expenseClaimRepository.findByEmployeeIdOrderByExpenseDateDesc(employee.getId())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ExpenseClaimDTO> getManagerQueue(String managerEmail) {
        User manager = userRepository.findByEmail(managerEmail)
                .orElseThrow(() -> new RuntimeException("Manager not found: " + managerEmail));
        return expenseClaimRepository.findByEmployeeManagerIdAndStatusOrderByCreatedAtDesc(manager.getId(), "PENDING_MANAGER")
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ExpenseClaimDTO> getFinanceQueue() {
        return expenseClaimRepository.findByStatusOrderByCreatedAtDesc("PENDING_FINANCE")
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ExpenseClaimDTO> getAllClaims() {
        return expenseClaimRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ExpenseClaimDTO approveByManager(Long claimId, ApproveExpenseRequest req, String managerEmail) {
        ExpenseClaim claim = expenseClaimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Expense claim not found: " + claimId));

        claim.setStatus("PENDING_FINANCE");
        claim.setManagerApprovalNotes(req != null && req.getNotes() != null ? req.getNotes() : "Approved by Manager");
        claim = expenseClaimRepository.save(claim);

        // Notify Employee
        notificationService.notify(
                claim.getEmployee(),
                "Expense Claim Manager Approval",
                "Your expense claim '" + claim.getTitle() + "' was approved by your manager and forwarded to Finance.",
                "EXPENSE",
                "/expenses"
        );

        return mapToDTO(claim);
    }

    @Transactional
    public ExpenseClaimDTO approveByFinance(Long claimId, ApproveExpenseRequest req, String financeEmail) {
        ExpenseClaim claim = expenseClaimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Expense claim not found: " + claimId));

        claim.setStatus("APPROVED");
        claim.setFinanceApprovalNotes(req != null && req.getNotes() != null ? req.getNotes() : "Approved by Finance & Accounts");
        claim.setPayrollMonth(req != null && req.getPayrollMonth() != null ? req.getPayrollMonth() : 11);
        claim.setPayrollYear(req != null && req.getPayrollYear() != null ? req.getPayrollYear() : 2026);
        claim = expenseClaimRepository.save(claim);

        // Notify Employee
        notificationService.notify(
                claim.getEmployee(),
                "Expense Claim Approved for Reimbursement",
                "Your reimbursement of ₹" + claim.getAmount() + " ('" + claim.getTitle() + "') was approved and routed to " +
                        claim.getPayrollMonth() + "/" + claim.getPayrollYear() + " Payroll Disbursement.",
                "EXPENSE",
                "/expenses"
        );

        return mapToDTO(claim);
    }

    @Transactional
    public ExpenseClaimDTO rejectClaim(Long claimId, RejectExpenseRequest req, String rejectedByEmail) {
        ExpenseClaim claim = expenseClaimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Expense claim not found: " + claimId));

        claim.setStatus("REJECTED");
        claim.setFinanceApprovalNotes(req != null && req.getReason() != null ? req.getReason() : "Claim rejected due to policy mismatch");
        claim = expenseClaimRepository.save(claim);

        // Notify Employee
        notificationService.notify(
                claim.getEmployee(),
                "Expense Claim Rejected",
                "Your expense claim '" + claim.getTitle() + "' was rejected. Reason: " + claim.getFinanceApprovalNotes(),
                "EXPENSE",
                "/expenses"
        );

        return mapToDTO(claim);
    }

    @PostConstruct
    public void seedDemoExpenses() {
        if (expenseClaimRepository.count() > 0) return;

        List<User> employees = userRepository.findAll();
        if (employees.isEmpty()) return;

        User emp1 = employees.get(0);
        User emp2 = employees.size() > 1 ? employees.get(1) : emp1;

        ExpenseClaim c1 = ExpenseClaim.builder()
                .employee(emp1)
                .title("Client Onsite Visit - Delhi Metro")
                .category("TRAVEL")
                .amount(4850.0)
                .expenseDate(LocalDate.now().minusDays(5))
                .description("Airport cab and domestic travel to client headquarters for architecture workshop.")
                .receiptFileName("cab_flight_invoice.pdf")
                .receiptUrl("/uploads/receipts/cab_flight_invoice.pdf")
                .status("PENDING_FINANCE")
                .managerApprovalNotes("Verified client billing milestone. Approved.")
                .build();

        ExpenseClaim c2 = ExpenseClaim.builder()
                .employee(emp1)
                .title("High-Speed Broadband Allowance Q4")
                .category("BROADBAND")
                .amount(1499.0)
                .expenseDate(LocalDate.now().minusDays(12))
                .description("Quarterly home fiber connection expense for WFH support.")
                .receiptFileName("fiber_broadband_bill.pdf")
                .receiptUrl("/uploads/receipts/fiber_broadband_bill.pdf")
                .status("APPROVED")
                .managerApprovalNotes("Standard WFH policy entitlement.")
                .financeApprovalNotes("Processed for Nov 2026 payroll credit.")
                .payrollMonth(11)
                .payrollYear(2026)
                .build();

        ExpenseClaim c3 = ExpenseClaim.builder()
                .employee(emp2)
                .title("AWS Certified Solutions Architect Exam")
                .category("EQUIPMENT")
                .amount(12500.0)
                .expenseDate(LocalDate.now().minusDays(2))
                .description("Professional certification exam fee under annual skill development budget.")
                .receiptFileName("aws_cert_receipt.pdf")
                .receiptUrl("/uploads/receipts/aws_cert_receipt.pdf")
                .status("PENDING_MANAGER")
                .build();

        expenseClaimRepository.saveAll(List.of(c1, c2, c3));
        log.info("Seeded initial expense claims for testing.");
    }

    private ExpenseClaimDTO mapToDTO(ExpenseClaim c) {
        return ExpenseClaimDTO.builder()
                .id(c.getId())
                .employeeId(c.getEmployee() != null ? c.getEmployee().getId() : null)
                .employeeName(c.getEmployee() != null ? c.getEmployee().getFirstName() + " " + c.getEmployee().getLastName() : "Staff")
                .employeeCode(c.getEmployee() != null ? c.getEmployee().getEmployeeCode() : "")
                .department(c.getEmployee() != null ? c.getEmployee().getDepartment() : "")
                .title(c.getTitle())
                .category(c.getCategory())
                .amount(c.getAmount())
                .expenseDate(c.getExpenseDate())
                .description(c.getDescription())
                .receiptFileName(c.getReceiptFileName())
                .receiptUrl(c.getReceiptUrl())
                .status(c.getStatus())
                .managerApprovalNotes(c.getManagerApprovalNotes())
                .financeApprovalNotes(c.getFinanceApprovalNotes())
                .payrollMonth(c.getPayrollMonth())
                .payrollYear(c.getPayrollYear())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
