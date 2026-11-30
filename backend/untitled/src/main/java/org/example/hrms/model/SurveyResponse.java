package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "survey_responses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurveyResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "survey_id", nullable = false)
    private PulseSurvey survey;

    @Column(nullable = false)
    private Integer rating; // 1 to 10 (9-10: Promoter, 7-8: Passive, 1-6: Detractor)

    @Column(length = 1000)
    private String comment;

    private String department; // anonymous demographic tracking

    private LocalDateTime submittedAt;

    @PrePersist
    public void prePersist() {
        if (this.submittedAt == null) {
            this.submittedAt = LocalDateTime.now();
        }
    }
}
