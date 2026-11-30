package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "lms_enrollments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseEnrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_id")
    private User assignedBy;

    @Column(nullable = false)
    private String status; // ENROLLED, IN_PROGRESS, COMPLETED

    private Integer progressPercentage; // 0 to 100

    private LocalDate deadline;

    private Integer score; // Final quiz score (0-100)

    private String certificateId; // e.g. "CERT-2026-XXXX"

    private LocalDateTime enrolledAt;

    private LocalDateTime completedAt;

    @PrePersist
    public void prePersist() {
        if (this.enrolledAt == null) {
            this.enrolledAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = "ENROLLED";
        }
        if (this.progressPercentage == null) {
            this.progressPercentage = 0;
        }
    }
}
