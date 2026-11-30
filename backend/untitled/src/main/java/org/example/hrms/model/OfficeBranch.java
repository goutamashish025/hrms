package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "office_branches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfficeBranch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String branchName; // e.g. "Bengaluru HQ (Whitefield)"

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(nullable = false)
    private Double radiusMeters; // e.g. 250 meters

    @Column(nullable = false)
    private String currencyCode; // INR, USD, EUR, GBP

    private boolean isHq;

    private String timezone;

    private Integer employeeCount;
}
