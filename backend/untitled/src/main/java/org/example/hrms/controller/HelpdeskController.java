package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.HelpdeskDTOs.*;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.HelpdeskService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/helpdesk")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class HelpdeskController {

    private final HelpdeskService helpdeskService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged in user not found: " + email));
    }

    // 1. Get Helpdesk KPI Stats
    @GetMapping("/stats")
    public ApiResponse<HelpdeskStatsDTO> getStats() {
        return new ApiResponse<>("success", "Stats retrieved", helpdeskService.getStats());
    }

    // 2. Get All Tickets (HR & ADMIN ONLY)
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<List<TicketSummaryDTO>> getAllTickets(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority
    ) {
        List<TicketSummaryDTO> list = helpdeskService.getAllTickets(category, status, priority);
        return new ApiResponse<>("success", "All tickets retrieved", list);
    }

    // 3. Get My Tickets (All employees)
    @GetMapping("/my-tickets")
    public ApiResponse<List<TicketSummaryDTO>> getMyTickets() {
        User user = getLoggedInUser();
        List<TicketSummaryDTO> list = helpdeskService.getMyTickets(user.getEmail());
        return new ApiResponse<>("success", "My tickets retrieved", list);
    }

    // 4. Get Ticket Detail with Comments
    @GetMapping("/{id}")
    public ApiResponse<TicketDetailDTO> getTicketDetail(@PathVariable Long id) {
        User user = getLoggedInUser();
        String role = user.getRole() != null ? user.getRole().name() : "EMPLOYEE";
        TicketDetailDTO detail = helpdeskService.getTicketDetail(id, user.getEmail(), role);
        return new ApiResponse<>("success", "Ticket details retrieved", detail);
    }

    // 5. Create Ticket (All employees)
    @PostMapping
    public ApiResponse<TicketSummaryDTO> createTicket(@RequestBody CreateTicketRequest request) {
        User user = getLoggedInUser();
        TicketSummaryDTO created = helpdeskService.createTicket(request, user.getEmail());
        return new ApiResponse<>("success", "Ticket " + created.getTicketNumber() + " submitted successfully", created);
    }

    // 6. Update Ticket Status / Assignee / Resolution (HR & ADMIN ONLY)
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<TicketDetailDTO> updateTicketStatus(
            @PathVariable Long id,
            @RequestBody UpdateTicketStatusRequest request
    ) {
        User user = getLoggedInUser();
        TicketDetailDTO updated = helpdeskService.updateTicketStatus(id, request, user.getEmail());
        return new ApiResponse<>("success", "Ticket status updated to " + updated.getStatus(), updated);
    }

    // 7. Post Comment to Ticket (Requester or HR/Admin)
    @PostMapping("/{id}/comments")
    public ApiResponse<CommentDTO> addComment(
            @PathVariable Long id,
            @RequestBody AddCommentRequest request
    ) {
        User user = getLoggedInUser();
        CommentDTO comment = helpdeskService.addComment(id, request, user.getEmail());
        return new ApiResponse<>("success", "Comment added successfully", comment);
    }
}
