package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "security_audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SecurityAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String actorEmail;

    private String actorRole;

    @Column(nullable = false)
    private String actionType; // SALARY_VIEW, COMPA_HIKE, MANAGER_TRANSFER, EXPENSE_APPROVAL, USER_ROLE_CHANGE, LETTER_ISSUED

    @Column(nullable = false)
    private String entityType; // User, ExpenseClaim, OfficialLetter, AppraisalReview

    private Long entityId;

    @Column(length = 2000)
    private String details;

    private String ipAddress;

    private LocalDateTime timestamp;

    @PrePersist
    public void prePersist() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
    }
}
