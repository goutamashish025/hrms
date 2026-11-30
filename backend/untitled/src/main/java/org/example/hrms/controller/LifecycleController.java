package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.LifecycleDTOs.*;
import org.example.hrms.model.User;
import org.example.hrms.service.LifecycleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lifecycle")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class LifecycleController {

    private final LifecycleService lifecycleService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Join / Onboard New Employee (HR & ADMIN ONLY)
    @PostMapping("/onboard")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<User> onboardEmployee(@RequestBody OnboardEmployeeRequest request) {
        User user = lifecycleService.onboardEmployee(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Employee onboarded successfully with Code: " + user.getEmployeeCode(), user);
    }

    // 2. Submit Resignation (For all employees)
    @PostMapping("/resignation")
    public ApiResponse<EmployeeExitDTO> submitResignation(@RequestBody ResignationRequest request) {
        EmployeeExitDTO exit = lifecycleService.submitResignation(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Resignation submitted successfully", exit);
    }

    // 3. Get My Exit Status (For all employees)
    @GetMapping("/my-exit")
    public ApiResponse<EmployeeExitDTO> getMyExit() {
        EmployeeExitDTO exit = lifecycleService.getMyExit(getLoggedInEmail());
        return new ApiResponse<>("success", "Exit status retrieved", exit);
    }

    // 4. View Organization Exit Queue (HR, ADMIN, MANAGER)
    @GetMapping("/exits")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<List<EmployeeExitDTO>> getAllExits(@RequestParam(required = false) String status) {
        List<EmployeeExitDTO> exits = lifecycleService.getAllExits(status);
        return new ApiResponse<>("success", "Exit records retrieved", exits);
    }

    // 5. Update Department Clearance Checklist (HR, ADMIN, MANAGER)
    @PutMapping("/exits/{id}/clearance")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<EmployeeExitDTO> updateClearance(
            @PathVariable Long id,
            @RequestBody ClearanceUpdateRequest request
    ) {
        EmployeeExitDTO updated = lifecycleService.updateClearance(id, request, getLoggedInEmail());
        return new ApiResponse<>("success", "Clearance updated for " + request.getDepartmentType(), updated);
    }

    // 6. Finalize Relief & Offboarding (HR & ADMIN ONLY)
    @PostMapping("/exits/{id}/relieve")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<EmployeeExitDTO> finalizeRelief(@PathVariable Long id) {
        EmployeeExitDTO relieved = lifecycleService.finalizeRelief(id, getLoggedInEmail());
        return new ApiResponse<>("success", "Employee officially relieved and account deactivated", relieved);
    }

    // 7. Get Official Relieving Letter
    @GetMapping("/exits/{id}/relieving-letter")
    public ApiResponse<RelievingLetterDTO> getRelievingLetter(@PathVariable Long id) {
        RelievingLetterDTO letter = lifecycleService.getRelievingLetter(id);
        return new ApiResponse<>("success", "Relieving letter generated", letter);
    }
}
