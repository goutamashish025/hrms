package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lms_courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String category; // COMPLIANCE, TECHNICAL, LEADERSHIP, SOFT_SKILLS

    @Column(length = 1500)
    private String description;

    @Column(nullable = false)
    private Integer durationMinutes;

    private boolean mandatory;

    private String targetDepartment; // ALL or specific

    @Column(length = 500)
    private String thumbnailUrl;

    @Column(length = 2000)
    private String syllabus;

    private String instructorName;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
