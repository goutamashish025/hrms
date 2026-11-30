package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.DeskBookingDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.DeskBookingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/desks")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class DeskBookingController {

    private final DeskBookingService deskBookingService;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<ApiResponse<List<WorkplaceDeskDTO>>> getDesks(
            @PathVariable Long branchId,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<WorkplaceDeskDTO> list = deskBookingService.getDesksWithStatus(branchId, floor, date);
        return ResponseEntity.ok(new ApiResponse<>("success", "Desks loaded", list));
    }

    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<DeskReservationHistoryDTO>> reserveDesk(@RequestBody ReserveDeskRequestDTO dto) {
        User user = getLoggedInUser();
        DeskReservationHistoryDTO res = deskBookingService.reserveDesk(user, dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Desk reserved successfully!", res));
    }

    @DeleteMapping("/reserve/{reservationId}")
    public ResponseEntity<ApiResponse<String>> cancelReservation(@PathVariable Long reservationId) {
        User user = getLoggedInUser();
        deskBookingService.cancelDeskReservation(reservationId, user);
        return ResponseEntity.ok(new ApiResponse<>("success", "Reservation cancelled successfully", null));
    }

    @GetMapping("/my-reservations")
    public ResponseEntity<ApiResponse<List<DeskReservationHistoryDTO>>> getMyReservations() {
        User user = getLoggedInUser();
        List<DeskReservationHistoryDTO> list = deskBookingService.getMyDeskReservations(user);
        return ResponseEntity.ok(new ApiResponse<>("success", "Reservations loaded", list));
    }

    @GetMapping("/rooms/branch/{branchId}")
    public ResponseEntity<ApiResponse<List<MeetingRoomDTO>>> getRooms(
            @PathVariable Long branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<MeetingRoomDTO> rooms = deskBookingService.getMeetingRooms(branchId, date);
        return ResponseEntity.ok(new ApiResponse<>("success", "Meeting rooms loaded", rooms));
    }

    @PostMapping("/rooms/reserve")
    public ResponseEntity<ApiResponse<RoomReservationDTO>> reserveRoom(@RequestBody ReserveRoomRequestDTO dto) {
        User user = getLoggedInUser();
        RoomReservationDTO res = deskBookingService.reserveMeetingRoom(user, dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Meeting room booked successfully!", res));
    }
}
