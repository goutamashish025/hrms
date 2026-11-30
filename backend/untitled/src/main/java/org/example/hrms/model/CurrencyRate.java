package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "currency_rates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String currencyCode; // INR, USD, EUR, GBP

    @Column(nullable = false)
    private String currencyName; // Indian Rupee, US Dollar, Euro, British Pound

    @Column(nullable = false)
    private String symbol; // ₹, $, €, £

    @Column(nullable = false)
    private Double exchangeRateToInr; // e.g. 1.0 for INR, 84.50 for USD, 91.20 for EUR

    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
