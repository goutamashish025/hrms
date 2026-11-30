package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "workplace_desks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkplaceDesk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "branch_id", nullable = false)
    private OfficeBranch branch;

    @Column(nullable = false)
    private String deskCode; // e.g. "BLR-F2-D104"

    @Column(nullable = false)
    private Integer floorNumber;

    @Column(nullable = false)
    private String deskType; // STANDARD, DUAL_MONITOR, STANDING_DESK, QUIET_POD, EXECUTIVE

    @Column(nullable = false)
    private String status; // AVAILABLE, MAINTENANCE

    @PrePersist
    public void prePersist() {
        if (status == null) status = "AVAILABLE";
        if (deskType == null) deskType = "STANDARD";
    }
}
