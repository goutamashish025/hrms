package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.OnboardingTaskDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.OnboardingTaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/onboarding-tasks")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class OnboardingTaskController {

    private final OnboardingTaskService taskService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @GetMapping("/my-tasks")
    public ResponseEntity<ApiResponse<EmployeeOnboardingProgressDTO>> getMyTasks() {
        User user = getLoggedInUser();
        EmployeeOnboardingProgressDTO res = taskService.getOrCreateTasksForEmployee(user.getId());
        return ResponseEntity.ok(new ApiResponse<>("success", "Tasks loaded", res));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<EmployeeOnboardingProgressDTO>> getEmployeeTasks(@PathVariable Long employeeId) {
        EmployeeOnboardingProgressDTO res = taskService.getOrCreateTasksForEmployee(employeeId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Employee tasks loaded", res));
    }

    @PostMapping("/{taskId}/toggle")
    public ResponseEntity<ApiResponse<OnboardingTaskItemDTO>> toggleTask(
            @PathVariable Long taskId,
            @RequestBody ToggleTaskDTO dto) {
        OnboardingTaskItemDTO res = taskService.toggleTask(taskId, dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Task status updated", res));
    }
}
