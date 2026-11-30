package org.example.hrms.dto;

import lombok.*;
import org.example.hrms.enums.Role;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateEmployeeDTO {

    private String firstName;
    private String lastName;
    private String phone;
    private String designation;
    private String department;
    private Role role;
    private Double salary;
    private Long managerId;
    private Boolean active;
    private LocalDate dateOfJoining;
    private LocalDate dateOfBirth;
}
