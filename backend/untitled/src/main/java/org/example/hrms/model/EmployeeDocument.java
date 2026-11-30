package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "employee_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User employee;

    @Column(nullable = false)
    private String docType; // AADHAAR_CARD, PAN_CARD, DEGREE_CERTIFICATE, OFFER_LETTER, EXPERIENCE_LETTER, OTHER

    @Column(nullable = false)
    private String fileName;

    private String originalFileName;

    private String contentType;

    private Long fileSize; // in bytes

    private String storagePath;

    @Builder.Default
    private String status = "PENDING_VERIFICATION"; // PENDING_VERIFICATION, VERIFIED, REJECTED

    private String verificationNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User verifiedBy;

    private LocalDateTime verifiedAt;

    private LocalDateTime uploadedAt;
}
