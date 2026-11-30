package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "meeting_rooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeetingRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "branch_id", nullable = false)
    private OfficeBranch branch;

    @Column(nullable = false)
    private String roomName; // e.g. "Ada Lovelace Boardroom"

    @Column(nullable = false)
    private Integer capacity;

    private String features; // "4K_DISPLAY, ZOOM_ROOM, WHITEBOARD"

    @Column(nullable = false)
    private String status; // AVAILABLE, IN_USE, MAINTENANCE

    @PrePersist
    public void prePersist() {
        if (status == null) status = "AVAILABLE";
        if (features == null) features = "4K_DISPLAY, ZOOM_ROOM";
    }
}
