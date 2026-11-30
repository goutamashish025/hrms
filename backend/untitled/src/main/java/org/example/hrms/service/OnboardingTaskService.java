package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.OnboardingTaskDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.OnboardingTask;
import org.example.hrms.model.User;
import org.example.hrms.repository.OnboardingTaskRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OnboardingTaskService {

    private final OnboardingTaskRepository taskRepository;
    private final UserRepository userRepository;

    @Transactional
    public EmployeeOnboardingProgressDTO getOrCreateTasksForEmployee(Long employeeId) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        List<OnboardingTask> tasks = taskRepository.findByEmployeeOrderByDueDayOffsetAsc(employee);

        if (tasks.isEmpty()) {
            tasks = seedDefaultOnboardingTasks(employee);
        }

        int total = tasks.size();
        int completed = (int) tasks.stream().filter(t -> Boolean.TRUE.equals(t.getCompleted())).count();
        int pct = total > 0 ? (completed * 100) / total : 0;

        return EmployeeOnboardingProgressDTO.builder()
                .employeeId(employee.getId())
                .employeeName(employee.getFirstName() + " " + employee.getLastName())
                .employeeCode(employee.getEmployeeCode())
                .designation(employee.getDesignation())
                .department(employee.getDepartment())
                .totalTasks(total)
                .completedTasks(completed)
                .completionPercentage(pct)
                .tasks(tasks.stream().map(this::toDTO).collect(Collectors.toList()))
                .build();
    }

    @Transactional
    public OnboardingTaskItemDTO toggleTask(Long taskId, ToggleTaskDTO dto) {
        OnboardingTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Onboarding task not found"));

        task.setCompleted(dto.getCompleted());
        task.setCompletedAt(Boolean.TRUE.equals(dto.getCompleted()) ? LocalDateTime.now() : null);
        task.setVerifiedBy(dto.getVerifiedBy());

        return toDTO(taskRepository.save(task));
    }

    private List<OnboardingTask> seedDefaultOnboardingTasks(User employee) {
        List<OnboardingTask> list = new ArrayList<>();

        list.add(OnboardingTask.builder()
                .employee(employee)
                .category("DOCUMENTATION")
                .title("Submit Signed NDA & Employment Agreement")
                .description("Review company IP assignment and NDA documents, sign via DocuSign, and upload.")
                .assignedRole("EMPLOYEE")
                .dueDayOffset(1)
                .completed(true)
                .completedAt(LocalDateTime.now().minusDays(2))
                .verifiedBy("HR Compliance")
                .build());

        list.add(OnboardingTask.builder()
                .employee(employee)
                .category("IT_HARDWARE")
                .title("Issue MacBook Pro & YubiKey Hardware Token")
                .description("IT department configures company laptop, MDM enrollment, and issue YubiKey 5C.")
                .assignedRole("IT_ADMIN")
                .dueDayOffset(1)
                .completed(true)
                .completedAt(LocalDateTime.now().minusDays(1))
                .verifiedBy("IT Systems Support")
                .build());

        list.add(OnboardingTask.builder()
                .employee(employee)
                .category("ACCESS_SECURITY")
                .title("Provision Google Workspace, GitHub & AWS Sandbox")
                .description("Provision SSO identity, MFA authentication, GitHub enterprise repo team, and cloud credentials.")
                .assignedRole("IT_ADMIN")
                .dueDayOffset(1)
                .completed(false)
                .build());

        list.add(OnboardingTask.builder()
                .employee(employee)
                .category("TEAM_SYNC")
                .title("Engineering Buddy & Mentor Introduction Sync")
                .description("Meet designated team buddy for codebase walkthrough, local dev environment setup, and architecture review.")
                .assignedRole("MANAGER")
                .dueDayOffset(3)
                .completed(false)
                .build());

        list.add(OnboardingTask.builder()
                .employee(employee)
                .category("TRAINING_COMPLIANCE")
                .title("Complete SOC2 & GDPR Security Compliance Courses")
                .description("Finish mandatory training modules on data privacy, phishing prevention, and clean desk policy in LMS.")
                .assignedRole("EMPLOYEE")
                .dueDayOffset(7)
                .completed(false)
                .build());

        list.add(OnboardingTask.builder()
                .employee(employee)
                .category("TEAM_SYNC")
                .title("Day 30 Manager Milestone Check-in")
                .description("Conduct 30-day performance check-in with manager to align on Q1 OKRs and ramp-up goals.")
                .assignedRole("MANAGER")
                .dueDayOffset(30)
                .completed(false)
                .build());

        return taskRepository.saveAll(list);
    }

    private OnboardingTaskItemDTO toDTO(OnboardingTask t) {
        return OnboardingTaskItemDTO.builder()
                .id(t.getId())
                .employeeId(t.getEmployee().getId())
                .employeeName(t.getEmployee().getFirstName() + " " + t.getEmployee().getLastName())
                .employeeCode(t.getEmployee().getEmployeeCode())
                .category(t.getCategory())
                .title(t.getTitle())
                .description(t.getDescription())
                .assignedRole(t.getAssignedRole())
                .dueDayOffset(t.getDueDayOffset())
                .completed(t.getCompleted())
                .completedAt(t.getCompletedAt())
                .verifiedBy(t.getVerifiedBy())
                .build();
    }
}
