package org.example.hrms.controller;

import lombok.*;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.enums.Role;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.leave.entity.LeaveBalance;
import org.example.hrms.leave.entity.LeaveType;
import org.example.hrms.leave.repository.LeaveBalanceRepository;
import org.example.hrms.leave.repository.LeaveTypeRepository;
import org.example.hrms.model.CompOffGrant;
import org.example.hrms.model.User;
import org.example.hrms.repository.CompOffGrantRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/comp-off")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CompOffController {

    private final CompOffGrantRepository compOffRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApplyCompOffRequest {
        private LocalDate workedDate;
        private Double days = 1.0;
        private String reason;
    }

    @PostMapping("/apply")
    @Transactional
    public ResponseEntity<ApiResponse<CompOffGrant>> applyCompOff(@RequestBody ApplyCompOffRequest req) {
        User user = getLoggedInUser();

        if (req.getWorkedDate() == null) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("error", "Worked date is required", null));
        }
        if (req.getWorkedDate().isAfter(LocalDate.now())) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("error", "Cannot claim comp-off for future dates", null));
        }

        CompOffGrant grant = CompOffGrant.builder()
                .employee(user)
                .workedDate(req.getWorkedDate())
                .compOffDays(req.getDays() != null ? req.getDays() : 1.0)
                .reason(req.getReason() != null ? req.getReason() : "Weekend / Holiday emergency production support")
                .status("PENDING")
                .build();

        CompOffGrant saved = compOffRepository.save(grant);
        return ResponseEntity.ok(new ApiResponse<>("success", "Comp-Off credit request submitted for manager approval", saved));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<CompOffGrant>>> getMyCompOffGrants() {
        User user = getLoggedInUser();
        List<CompOffGrant> list = compOffRepository.findByEmployeeOrderByWorkedDateDesc(user);
        return ResponseEntity.ok(new ApiResponse<>("success", "Comp-Off requests loaded", list));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<CompOffGrant>>> getPendingCompOffGrants() {
        User user = getLoggedInUser();
        List<CompOffGrant> list;

        if (user.getRole() == Role.ADMIN || user.getRole() == Role.HR_MANAGER ||
                "mohit@gmail.com".equalsIgnoreCase(user.getEmail()) ||
                "goutamashish025@gmail.com".equalsIgnoreCase(user.getEmail()) ||
                "ashish@gmail.com".equalsIgnoreCase(user.getEmail())) {
            list = compOffRepository.findByStatusOrderByAppliedAtDesc("PENDING").stream()
                    .filter(c -> !java.util.Objects.equals(c.getEmployee().getId(), user.getId()))
                    .toList();
        } else {
            list = compOffRepository.findPendingForManagerOrDept(user, user.getDepartment()).stream()
                    .filter(c -> !java.util.Objects.equals(c.getEmployee().getId(), user.getId()))
                    .toList();
        }
        return ResponseEntity.ok(new ApiResponse<>("success", "Pending comp-off requests loaded", list));
    }

    @PutMapping("/{id}/approve")
    @Transactional
    public ResponseEntity<ApiResponse<String>> approveCompOff(@PathVariable Long id) {
        User manager = getLoggedInUser();
        CompOffGrant grant = compOffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comp-off grant not found with id: " + id));

        grant.setStatus("APPROVED");
        grant.setApprovedBy(manager);
        grant.setProcessedAt(LocalDateTime.now());
        compOffRepository.save(grant);

        // Find or create "Compensatory Off" LeaveType
        LeaveType compOffType = leaveTypeRepository.findAll().stream()
                .filter(lt -> lt.getName().toLowerCase().contains("comp"))
                .findFirst()
                .orElseGet(() -> leaveTypeRepository.save(LeaveType.builder().name("Compensatory Off").build()));

        // Add +days to user's leave balance
        LeaveBalance balance = leaveBalanceRepository.findByEmployeeAndLeaveType(grant.getEmployee(), compOffType)
                .orElseGet(() -> LeaveBalance.builder()
                        .employee(grant.getEmployee())
                        .leaveType(compOffType)
                        .totalAllocated(0.0)
                        .usedLeaves(0.0)
                        .remainingLeaves(0.0)
                        .build());

        double daysToAdd = grant.getCompOffDays() != null ? grant.getCompOffDays() : 1.0;
        balance.setTotalAllocated(balance.getTotalAllocated() + daysToAdd);
        balance.setRemainingLeaves(balance.getRemainingLeaves() + daysToAdd);
        leaveBalanceRepository.save(balance);

        return ResponseEntity.ok(new ApiResponse<>("success", "Comp-off approved and " + daysToAdd + " day(s) credited to leave balance", "Approved"));
    }

    @PutMapping("/{id}/reject")
    @Transactional
    public ResponseEntity<ApiResponse<String>> rejectCompOff(
            @PathVariable Long id,
            @RequestParam(required = false) String notes) {
        User manager = getLoggedInUser();
        CompOffGrant grant = compOffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comp-off grant not found with id: " + id));

        grant.setStatus("REJECTED");
        grant.setApprovedBy(manager);
        grant.setManagerNotes(notes != null ? notes : "Comp-off request rejected by manager");
        grant.setProcessedAt(LocalDateTime.now());
        compOffRepository.save(grant);

        return ResponseEntity.ok(new ApiResponse<>("success", "Comp-off request rejected", "Rejected"));
    }
}
