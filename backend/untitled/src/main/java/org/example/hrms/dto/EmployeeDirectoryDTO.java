package org.example.hrms.dto;

import lombok.*;
import org.example.hrms.enums.Role;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDirectoryDTO {

    private Long id;
    private String employeeCode;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private String designation;
    private String department;
    private Role role;
    private Boolean active;
    private LocalDate dateOfJoining;
    private LocalDate dateOfBirth;

    // Manager Information
    private Long managerId;
    private String managerName;
    private String managerEmail;

    // Confidential (only visible to HR/ADMIN)
    private Double salary;

    // Visual
    private String avatarUrl;
}
