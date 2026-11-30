package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.ShiftSwapDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.ShiftSwapService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shift-swaps")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ShiftSwapController {

    private final ShiftSwapService swapService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @PostMapping("/request")
    public ResponseEntity<ApiResponse<ShiftSwapItemDTO>> createRequest(@RequestBody CreateSwapRequestDTO dto) {
        User user = getLoggedInUser();
        ShiftSwapItemDTO res = swapService.createSwapRequest(user, dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Shift swap request sent to peer", res));
    }

    @GetMapping("/my-requests")
    public ResponseEntity<ApiResponse<List<ShiftSwapItemDTO>>> getMyRequests() {
        User user = getLoggedInUser();
        List<ShiftSwapItemDTO> list = swapService.getMySwapRequests(user);
        return ResponseEntity.ok(new ApiResponse<>("success", "My swap requests retrieved", list));
    }

    @GetMapping("/incoming")
    public ResponseEntity<ApiResponse<List<ShiftSwapItemDTO>>> getIncomingPeerRequests() {
        User user = getLoggedInUser();
        List<ShiftSwapItemDTO> list = swapService.getIncomingPeerRequests(user);
        return ResponseEntity.ok(new ApiResponse<>("success", "Incoming peer swap requests retrieved", list));
    }

    @GetMapping("/manager-pending")
    public ResponseEntity<ApiResponse<List<ShiftSwapItemDTO>>> getManagerPending() {
        User user = getLoggedInUser();
        List<ShiftSwapItemDTO> list = swapService.getManagerPendingApprovals(user);
        return ResponseEntity.ok(new ApiResponse<>("success", "Team swap requests retrieved for manager", list));
    }

    @PostMapping("/{id}/peer-respond")
    public ResponseEntity<ApiResponse<ShiftSwapItemDTO>> respondAsPeer(
            @PathVariable Long id,
            @RequestBody PeerResponseDTO dto) {
        User user = getLoggedInUser();
        ShiftSwapItemDTO res = swapService.respondAsPeer(id, user, dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Peer response submitted", res));
    }

    @PostMapping("/{id}/manager-review")
    public ResponseEntity<ApiResponse<ShiftSwapItemDTO>> reviewAsManager(
            @PathVariable Long id,
            @RequestBody ManagerApprovalDTO dto) {
        User user = getLoggedInUser();
        ShiftSwapItemDTO res = swapService.reviewAsManager(id, user, dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Manager decision recorded", res));
    }
}
