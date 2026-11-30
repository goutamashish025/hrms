package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "salary_grades")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalaryGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String gradeCode; // L1, L2, L3, L4, L5, L6

    @Column(nullable = false)
    private String gradeName; // Associate, Mid-Level, Senior, Lead, Principal, Director

    @Column(nullable = false)
    private Double minSalary;

    @Column(nullable = false)
    private Double midSalary;

    @Column(nullable = false)
    private Double maxSalary;

    private Double experienceYearsMin;

    private Double experienceYearsMax;

    private String description;
}
