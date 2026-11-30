package org.example.hrms.controller;

import lombok.*;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EmployeeProfileController {

    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Profile360DTO {
        private Long id;
        private String employeeCode;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String designation;
        private String department;
        private String role;
        private Double salary;
        private String dateOfJoining;
        private String dateOfBirth;

        // Manager Info
        private Long managerId;
        private String managerName;
        private String managerEmail;

        // Banking Details
        private String bankAccountNumber;
        private String bankName;
        private String ifscCode;
        private String accountHolderName;

        // Statutory & Compliance
        private String panNumber;
        private String aadhaarNumber;
        private String uanNumber;
        private String pfNumber;

        // Personal & Emergency
        private String bloodGroup;
        private String maritalStatus;
        private String emergencyContactName;
        private String emergencyContactPhone;
        private String emergencyContactRelation;
        private String currentAddress;
        private String permanentAddress;
    }

    @GetMapping("/me")
    @Transactional
    public ResponseEntity<ApiResponse<Profile360DTO>> getMyProfile() {
        User u = getLoggedInUser();

        // Seed default demo statutory & bank details if null
        boolean updated = false;
        if (u.getBankAccountNumber() == null || u.getBankAccountNumber().isBlank()) {
            u.setBankAccountNumber("9876543210123");
            u.setBankName("HDFC Bank Ltd.");
            u.setIfscCode("HDFC0001234");
            u.setAccountHolderName(u.getFirstName() + " " + u.getLastName());
            updated = true;
        }
        if (u.getPanNumber() == null || u.getPanNumber().isBlank()) {
            u.setPanNumber("ABCDE1234F");
            u.setAadhaarNumber("XXXX-XXXX-4589");
            u.setUanNumber("101234567890");
            u.setPfNumber("MH/BAN/0012345/000/0001");
            updated = true;
        }
        if (u.getBloodGroup() == null || u.getBloodGroup().isBlank()) {
            u.setBloodGroup("O+ Positive");
            u.setMaritalStatus("Single");
            u.setEmergencyContactName("Family Contact");
            u.setEmergencyContactPhone("+91 98765 00000");
            u.setEmergencyContactRelation("Parent / Guardian");
            u.setCurrentAddress("Tower B, Cyber City, Tech Corridor, Bangalore - 560103");
            u.setPermanentAddress("Tower B, Cyber City, Tech Corridor, Bangalore - 560103");
            updated = true;
        }
        if (updated) {
            userRepository.save(u);
        }

        Profile360DTO dto = Profile360DTO.builder()
                .id(u.getId())
                .employeeCode(u.getEmployeeCode())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .designation(u.getDesignation())
                .department(u.getDepartment())
                .role(u.getRole() != null ? u.getRole().name() : "EMPLOYEE")
                .salary(u.getSalary())
                .dateOfJoining(u.getDateOfJoining() != null ? u.getDateOfJoining().toString() : "2024-01-15")
                .dateOfBirth(u.getDateOfBirth() != null ? u.getDateOfBirth().toString() : "1998-05-20")
                .managerId(u.getManager() != null ? u.getManager().getId() : null)
                .managerName(u.getManager() != null ? u.getManager().getFirstName() + " " + u.getManager().getLastName() : "Executive Leadership")
                .managerEmail(u.getManager() != null ? u.getManager().getEmail() : "admin@enterprise.com")
                .bankAccountNumber(u.getBankAccountNumber())
                .bankName(u.getBankName())
                .ifscCode(u.getIfscCode())
                .accountHolderName(u.getAccountHolderName())
                .panNumber(u.getPanNumber())
                .aadhaarNumber(u.getAadhaarNumber())
                .uanNumber(u.getUanNumber())
                .pfNumber(u.getPfNumber())
                .bloodGroup(u.getBloodGroup())
                .maritalStatus(u.getMaritalStatus())
                .emergencyContactName(u.getEmergencyContactName())
                .emergencyContactPhone(u.getEmergencyContactPhone())
                .emergencyContactRelation(u.getEmergencyContactRelation())
                .currentAddress(u.getCurrentAddress())
                .permanentAddress(u.getPermanentAddress())
                .build();

        return ResponseEntity.ok(new ApiResponse<>("success", "Profile loaded", dto));
    }

    @PutMapping("/me")
    @Transactional
    public ResponseEntity<ApiResponse<Profile360DTO>> updateMyProfile(@RequestBody Profile360DTO req) {
        User u = getLoggedInUser();

        if (req.getPhone() != null && !req.getPhone().isBlank()) u.setPhone(req.getPhone());
        if (req.getBankAccountNumber() != null) u.setBankAccountNumber(req.getBankAccountNumber());
        if (req.getBankName() != null) u.setBankName(req.getBankName());
        if (req.getIfscCode() != null) u.setIfscCode(req.getIfscCode());
        if (req.getAccountHolderName() != null) u.setAccountHolderName(req.getAccountHolderName());

        if (req.getPanNumber() != null) u.setPanNumber(req.getPanNumber());
        if (req.getAadhaarNumber() != null) u.setAadhaarNumber(req.getAadhaarNumber());
        if (req.getUanNumber() != null) u.setUanNumber(req.getUanNumber());
        if (req.getPfNumber() != null) u.setPfNumber(req.getPfNumber());

        if (req.getBloodGroup() != null) u.setBloodGroup(req.getBloodGroup());
        if (req.getMaritalStatus() != null) u.setMaritalStatus(req.getMaritalStatus());
        if (req.getEmergencyContactName() != null) u.setEmergencyContactName(req.getEmergencyContactName());
        if (req.getEmergencyContactPhone() != null) u.setEmergencyContactPhone(req.getEmergencyContactPhone());
        if (req.getEmergencyContactRelation() != null) u.setEmergencyContactRelation(req.getEmergencyContactRelation());
        if (req.getCurrentAddress() != null) u.setCurrentAddress(req.getCurrentAddress());
        if (req.getPermanentAddress() != null) u.setPermanentAddress(req.getPermanentAddress());

        userRepository.save(u);
        return getMyProfile();
    }
}
