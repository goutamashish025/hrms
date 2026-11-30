package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "shift_swap_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShiftSwapRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User requester;

    @Column(nullable = false)
    private LocalDate requesterDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "requester_shift_id", nullable = false)
    private Shift requesterShift;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_peer_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User targetPeer;

    @Column(nullable = false)
    private LocalDate targetDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "target_shift_id", nullable = false)
    private Shift targetShift;

    @Column(length = 500)
    private String reason;

    @Column(nullable = false)
    private String peerStatus; // PENDING_PEER, PEER_ACCEPTED, PEER_DECLINED

    @Column(nullable = false)
    private String managerStatus; // PENDING_MANAGER, APPROVED, REJECTED

    private String peerComment;

    private String managerComment;

    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (peerStatus == null) peerStatus = "PENDING_PEER";
        if (managerStatus == null) managerStatus = "PENDING_MANAGER";
    }
}
