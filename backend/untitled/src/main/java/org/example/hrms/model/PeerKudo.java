package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "peer_kudos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PeerKudo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User receiver;

    @Column(nullable = false)
    private String badge; // INNOVATION, CUSTOMER_OBSESSION, TEAM_PLAYER, PROBLEM_SOLVER, SPEED

    @Column(nullable = false, length = 1000)
    private String message;

    private Integer pointsAwarded;

    private Integer likesCount;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (pointsAwarded == null) pointsAwarded = 50;
        if (likesCount == null) likesCount = 0;
    }
}
