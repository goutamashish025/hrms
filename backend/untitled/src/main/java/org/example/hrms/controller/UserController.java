package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.EmployeeDirectoryDTO;
import org.example.hrms.dto.UpdateEmployeeDTO;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user not found: " + email));
    }

    // 1. Employee Directory (Search, Filter by Department/Role, Pagination)
    @GetMapping("/directory")
    public ApiResponse<Page<EmployeeDirectoryDTO>> getDirectory(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        User currentUser = getLoggedInUser();
        Page<EmployeeDirectoryDTO> result = userService.getDirectory(
                search, department, role, active, page, size, currentUser
        );
        return new ApiResponse<>("success", "Employee directory retrieved successfully", result);
    }

    // 2. Distinct Departments List
    @GetMapping("/departments")
    public ApiResponse<List<String>> getDepartments() {
        List<String> departments = userService.getDepartments();
        return new ApiResponse<>("success", "Departments retrieved", departments);
    }

    // 3. Employee Profile Details
    @GetMapping("/{id}/profile")
    public ApiResponse<EmployeeDirectoryDTO> getProfile(@PathVariable Long id) {
        User currentUser = getLoggedInUser();
        EmployeeDirectoryDTO profile = userService.getProfile(id, currentUser);
        return new ApiResponse<>("success", "Employee profile retrieved", profile);
    }

    // 4. Update Employee (HR/Admin only)
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<EmployeeDirectoryDTO> updateEmployee(
            @PathVariable Long id,
            @RequestBody UpdateEmployeeDTO dto
    ) {
        User currentUser = getLoggedInUser();
        EmployeeDirectoryDTO updated = userService.updateEmployee(id, dto, currentUser);
        return new ApiResponse<>("success", "Employee updated successfully", updated);
    }

    // 5. Toggle Active Status (HR/Admin only)
    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<Boolean> toggleActiveStatus(@PathVariable Long id) {
        boolean newStatus = userService.toggleActiveStatus(id);
        return new ApiResponse<>("success", "Employee status updated to " + (newStatus ? "Active" : "Inactive"), newStatus);
    }

    // Legacy endpoints for compatibility
    @GetMapping
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public User getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok("User deleted successfully");
    }
}
