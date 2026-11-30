package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reward_catalog")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RewardItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category; // SWAG, VOUCHER, WELLNESS, TECH

    @Column(nullable = false)
    private Integer costPoints;

    private String icon;

    @Column(length = 500)
    private String description;

    private Integer stockQuantity;

    private Boolean active;

    @PrePersist
    public void prePersist() {
        if (active == null) active = true;
        if (stockQuantity == null) stockQuantity = 50;
    }
}
