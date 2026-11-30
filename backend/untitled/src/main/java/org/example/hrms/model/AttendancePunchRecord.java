package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance_punches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendancePunchRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private OfficeBranch branch;

    @Column(nullable = false)
    private String punchType; // CHECK_IN, CHECK_OUT

    private Double latitude;

    private Double longitude;

    private Double distanceMeters;

    private boolean withinGeofence;

    private String selfieUrl;

    private Double workHoursToday;

    private Double overtimeHours;

    private Double compOffEarned;

    private LocalDateTime punchTime;

    @PrePersist
    public void prePersist() {
        if (this.punchTime == null) {
            this.punchTime = LocalDateTime.now();
        }
    }
}
