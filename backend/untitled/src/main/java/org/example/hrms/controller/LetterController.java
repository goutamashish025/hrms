package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.LetterDTOs.*;
import org.example.hrms.service.LetterService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/letters")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class LetterController {

    private final LetterService letterService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Generate Official Letter (HR & Admin ONLY)
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<OfficialLetterDTO> generateLetter(@RequestBody GenerateLetterRequest request) {
        OfficialLetterDTO letter = letterService.generateOfficialLetter(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Official letter generated successfully: " + letter.getReferenceNumber(), letter);
    }

    // 2. Get All Issued Letters (HR & Admin)
    @GetMapping
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<List<OfficialLetterDTO>> getAllLetters() {
        List<OfficialLetterDTO> letters = letterService.getAllLetters();
        return new ApiResponse<>("success", "Issued letters retrieved", letters);
    }

    // 2b. Get My Issued Letters (Available to EVERYONE / Regular Employees)
    @GetMapping("/my-letters")
    public ApiResponse<List<OfficialLetterDTO>> getMyLetters() {
        List<OfficialLetterDTO> letters = letterService.getMyLetters(getLoggedInEmail());
        return new ApiResponse<>("success", "My official letters retrieved", letters);
    }

    // 3. Get Letters for an Employee (Employee & HR)
    @GetMapping("/employee/{id}")
    public ApiResponse<List<OfficialLetterDTO>> getEmployeeLetters(@PathVariable Long id) {
        List<OfficialLetterDTO> letters = letterService.getEmployeeLetters(id);
        return new ApiResponse<>("success", "Employee letters retrieved", letters);
    }

    // 4. View / Preview Letter
    @GetMapping("/{id}")
    public ApiResponse<OfficialLetterDTO> getLetterById(@PathVariable Long id) {
        OfficialLetterDTO letter = letterService.getLetterById(id);
        return new ApiResponse<>("success", "Letter retrieved", letter);
    }
}
