package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "company_announcements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyAnnouncement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(nullable = false, length = 40)
    @Builder.Default
    private String category = "GENERAL"; // POLICY_UPDATE, URGENT_NOTICE, CELEBRATION, GENERAL

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String priority = "NORMAL"; // NORMAL, HIGH, CRITICAL

    @Column(length = 60)
    @Builder.Default
    private String targetDepartment = "ALL";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User author;

    @Builder.Default
    private boolean pinned = false;

    private LocalDateTime publishedAt;

    private LocalDate expiresAt;
}
