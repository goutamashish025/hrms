package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;

@Entity
@Table(name = "shifts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // e.g. General Shift, Morning Shift, Afternoon Shift, Night Shift

    @Column(nullable = false, unique = true, length = 20)
    private String shiftCode; // e.g. GEN, MORN, AFTN, NGHT

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    @Builder.Default
    private int graceTimeMinutes = 15; // Tolerance before marked late

    @Builder.Default
    private boolean nightShift = false;

    @Builder.Default
    private String color = "#3b82f6"; // Hex color badge for UI calendar

    private String description;
}
