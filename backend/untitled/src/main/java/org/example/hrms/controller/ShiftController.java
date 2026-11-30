package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.ShiftDTOs.*;
import org.example.hrms.model.Shift;
import org.example.hrms.service.ShiftService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ShiftController {

    private final ShiftService shiftService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Get All Defined Shifts
    @GetMapping
    public ApiResponse<List<Shift>> getAllShifts() {
        return new ApiResponse<>("success", "Shifts fetched successfully", shiftService.getAllShifts());
    }

    // 2. Create or Update a Shift Definition (HR & ADMIN ONLY)
    @PostMapping
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<Shift> createOrUpdateShift(@RequestBody Shift shift) {
        Shift saved = shiftService.createOrUpdateShift(shift);
        return new ApiResponse<>("success", "Shift configured successfully", saved);
    }

    // 3. Assign Shift to an Employee
    @PostMapping("/assign")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<RosterEntryDTO> assignShift(@RequestBody AssignShiftRequest request) {
        RosterEntryDTO dto = shiftService.assignShift(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Shift assigned successfully", dto);
    }

    // 4. Bulk Assign Shifts (e.g. to a whole department)
    @PostMapping("/bulk-assign")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<Map<String, Object>> bulkAssignShifts(@RequestBody BulkShiftAssignRequest request) {
        Map<String, Object> result = shiftService.bulkAssignShifts(request, getLoggedInEmail());
        return new ApiResponse<>("success", (String) result.get("message"), result);
    }

    // 5. Get Shift Roster Calendar (for Manager / HR view)
    @GetMapping("/calendar")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<List<RosterEntryDTO>> getRosterCalendar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String department
    ) {
        List<RosterEntryDTO> calendar = shiftService.getRosterCalendar(startDate, endDate, department);
        return new ApiResponse<>("success", "Roster calendar retrieved successfully", calendar);
    }

    // 6. Get Current User's Personal Schedule (For ALL employees)
    @GetMapping("/my-roster")
    public ApiResponse<List<RosterEntryDTO>> getMyRoster(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<RosterEntryDTO> roster = shiftService.getMyRoster(getLoggedInEmail(), startDate, endDate);
        return new ApiResponse<>("success", "My roster schedule retrieved successfully", roster);
    }

    // 7. Delete Shift Assignment
    @DeleteMapping("/roster/{id}")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN','MANAGER')")
    public ApiResponse<Void> deleteAssignment(@PathVariable Long id) {
        shiftService.deleteAssignment(id);
        return new ApiResponse<>("success", "Shift assignment removed successfully", null);
    }
}
