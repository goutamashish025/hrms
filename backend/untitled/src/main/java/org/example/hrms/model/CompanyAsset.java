package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "company_assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String assetTag; // e.g. AST-LPT-001

    @Column(nullable = false)
    private String name; // e.g. MacBook Pro 16" M3 Max

    @Column(nullable = false, length = 50)
    private String category; // LAPTOP, MONITOR, MOBILE, ACCESS_KEY, PERIPHERAL

    @Column(nullable = false, length = 100)
    private String serialNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User assignedTo;

    private LocalDate allocatedDate;

    private LocalDate returnDate;

    @Builder.Default
    private String status = "AVAILABLE"; // AVAILABLE, ALLOCATED, MAINTENANCE, RETIRED

    @Builder.Default
    private String conditionState = "GOOD"; // NEW, GOOD, FAIR, DAMAGED

    private String specifications; // e.g. "32GB RAM, 1TB SSD, Space Black"

    private String notes;

    private LocalDateTime createdAt;
}
