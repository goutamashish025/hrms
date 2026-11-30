package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.DashboardStatsDTO;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.DashboardService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @GetMapping("/stats")
    public ApiResponse<DashboardStatsDTO> getDashboardStats() {
        User user = getLoggedInUser();
        DashboardStatsDTO stats = dashboardService.getDashboardStats(user);
        return new ApiResponse<>("success", "Dashboard stats retrieved successfully", stats);
    }
}
