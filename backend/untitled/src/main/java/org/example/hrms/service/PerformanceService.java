package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.PerformanceDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.AppraisalReview;
import org.example.hrms.model.Goal;
import org.example.hrms.model.User;
import org.example.hrms.repository.AppraisalReviewRepository;
import org.example.hrms.repository.GoalRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PerformanceService {

    private final GoalRepository goalRepository;
    private final AppraisalReviewRepository appraisalRepository;
    private final UserRepository userRepository;

    @PostConstruct
    public void init() {
        if (goalRepository.count() == 0) {
            seedSampleGoalsAndAppraisals();
        }
    }

    private void seedSampleGoalsAndAppraisals() {
        try {
            List<User> users = userRepository.findAll();
            if (users.size() < 4) return;

            User emp1 = users.get(0); // Goutam / Admin
            User emp2 = users.get(1); // Neha
            User manager = users.size() > 2 ? users.get(2) : emp2;

            List<Goal> goals = List.of(
                    Goal.builder()
                            .employee(emp1)
                            .title("Deploy Automated CI/CD Pipelines with Docker & Kubernetes")
                            .description("Reduce production deployment downtime by 70% and integrate zero-downtime rolling updates.")
                            .category("COMPANY_OKR")
                            .quarter("Q4-2026")
                            .progressPercentage(85)
                            .status("IN_PROGRESS")
                            .dueDate(LocalDate.now().plusDays(20))
                            .managerFeedback("Great velocity. Helm charts look solid.")
                            .createdAt(LocalDateTime.now().minusMonths(2))
                            .updatedAt(LocalDateTime.now().minusDays(3))
                            .build(),
                    Goal.builder()
                            .employee(emp1)
                            .title("Architect Multi-Factor Authentication (MFA) & SSO")
                            .description("Implement FIDO2 / WebAuthn hardware token authentication support across internal portals.")
                            .category("TEAM")
                            .quarter("Q4-2026")
                            .progressPercentage(100)
                            .status("COMPLETED")
                            .dueDate(LocalDate.now().minusDays(5))
                            .managerFeedback("Delivered ahead of sprint schedule.")
                            .createdAt(LocalDateTime.now().minusMonths(3))
                            .updatedAt(LocalDateTime.now().minusDays(5))
                            .build(),
                    Goal.builder()
                            .employee(emp2)
                            .title("Enterprise Talent Onboarding & Attrition Control")
                            .description("Lower 90-day early attrition below 4% and standardize digital credential vaults.")
                            .category("INDIVIDUAL")
                            .quarter("Q4-2026")
                            .progressPercentage(70)
                            .status("IN_PROGRESS")
                            .dueDate(LocalDate.now().plusDays(30))
                            .createdAt(LocalDateTime.now().minusMonths(1))
                            .updatedAt(LocalDateTime.now().minusDays(2))
                            .build()
            );
            goalRepository.saveAll(goals);

            // Seed Appraisals
            AppraisalReview app1 = AppraisalReview.builder()
                    .employee(emp1)
                    .reviewer(manager)
                    .cycleYear(2026)
                    .cycleType("ANNUAL")
                    .selfRating(4.5)
                    .selfComments("Spearheaded core cloud architecture, migrated authentication services, and maintained 99.98% system uptime.")
                    .managerRating(4.8)
                    .managerFeedback("Outstanding engineering leadership. Proactively resolves architectural bottlenecks.")
                    .technicalScore(4.9)
                    .deliveryScore(4.7)
                    .leadershipScore(4.8)
                    .finalScore(4.8)
                    .performanceBand("EXCEEDS_EXPECTATIONS")
                    .recommendedHikePercentage(16.5)
                    .promotionRecommended(true)
                    .status("COMPLETED")
                    .createdAt(LocalDateTime.now().minusMonths(1))
                    .completedAt(LocalDateTime.now().minusDays(5))
                    .build();

            AppraisalReview app2 = AppraisalReview.builder()
                    .employee(emp2)
                    .reviewer(manager)
                    .cycleYear(2026)
                    .cycleType("ANNUAL")
                    .selfRating(4.2)
                    .selfComments("Streamlined HR operations and successfully onboarded 350+ staff across 8 departments.")
                    .managerRating(4.3)
                    .managerFeedback("Consistent delivery and exceptional cross-functional alignment.")
                    .technicalScore(4.2)
                    .deliveryScore(4.5)
                    .leadershipScore(4.2)
                    .finalScore(4.3)
                    .performanceBand("MEETS_EXPECTATIONS")
                    .recommendedHikePercentage(12.0)
                    .promotionRecommended(false)
                    .status("MANAGER_REVIEW_PENDING")
                    .createdAt(LocalDateTime.now().minusWeeks(2))
                    .build();

            appraisalRepository.saveAll(List.of(app1, app2));
            log.info("Seeded initial goals and performance appraisals.");
        } catch (Exception e) {
            log.warn("Failed to seed performance: {}", e.getMessage());
        }
    }

    // ==========================================
    // GOALS & OKRs
    // ==========================================
    @Transactional
    public GoalDTO createGoal(CreateGoalRequest req, String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + employeeEmail));

        Goal goal = Goal.builder()
                .employee(employee)
                .title(req.getTitle().trim())
                .description(req.getDescription())
                .category(req.getCategory() != null ? req.getCategory().toUpperCase().trim() : "INDIVIDUAL")
                .quarter(req.getQuarter() != null ? req.getQuarter().trim() : "Q4-2026")
                .progressPercentage(Math.min(100, Math.max(0, req.getProgressPercentage())))
                .status(req.getProgressPercentage() >= 100 ? "COMPLETED" : "IN_PROGRESS")
                .dueDate(req.getDueDate())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Goal saved = goalRepository.save(goal);
        return mapToGoalDTO(saved);
    }

    @Transactional
    public GoalDTO updateGoalProgress(Long id, UpdateGoalProgressRequest req) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found: " + id));

        int prog = Math.min(100, Math.max(0, req.getProgressPercentage()));
        goal.setProgressPercentage(prog);
        if (req.getStatus() != null) {
            goal.setStatus(req.getStatus());
        } else if (prog >= 100) {
            goal.setStatus("COMPLETED");
        }

        if (req.getManagerFeedback() != null) {
            goal.setManagerFeedback(req.getManagerFeedback());
        }

        goal.setUpdatedAt(LocalDateTime.now());
        Goal saved = goalRepository.save(goal);
        return mapToGoalDTO(saved);
    }

    public List<GoalDTO> getMyGoals(String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + employeeEmail));
        return goalRepository.findByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .stream().map(this::mapToGoalDTO).collect(Collectors.toList());
    }

    public List<GoalDTO> getAllGoals() {
        return goalRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::mapToGoalDTO).collect(Collectors.toList());
    }

    @Transactional
    public void deleteGoal(Long id) {
        goalRepository.deleteById(id);
    }

    // ==========================================
    // APPRAISAL REVIEWS
    // ==========================================
    public AppraisalReviewDTO getMyActiveAppraisal(String employeeEmail, int year) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + employeeEmail));

        AppraisalReview review = appraisalRepository.findByEmployeeIdAndCycleYear(employee.getId(), year)
                .orElseGet(() -> {
                    // Create default review shell if not exists
                    AppraisalReview newApp = AppraisalReview.builder()
                            .employee(employee)
                            .reviewer(employee.getManager())
                            .cycleYear(year)
                            .cycleType("ANNUAL")
                            .status("SELF_REVIEW_PENDING")
                            .createdAt(LocalDateTime.now())
                            .build();
                    return appraisalRepository.save(newApp);
                });

        return mapToAppraisalDTO(review);
    }

    public List<AppraisalReviewDTO> getAllAppraisals(int year) {
        return appraisalRepository.findByCycleYearOrderByFinalScoreDesc(year)
                .stream().map(this::mapToAppraisalDTO).collect(Collectors.toList());
    }

    @Transactional
    public AppraisalReviewDTO submitSelfReview(Long id, SubmitSelfReviewRequest req, String employeeEmail) {
        AppraisalReview review = appraisalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appraisal not found: " + id));

        review.setSelfRating(req.getSelfRating());
        review.setSelfComments(req.getSelfComments());
        review.setStatus("MANAGER_REVIEW_PENDING");

        AppraisalReview saved = appraisalRepository.save(review);
        return mapToAppraisalDTO(saved);
    }

    @Transactional
    public AppraisalReviewDTO evaluateAppraisal(Long id, ManagerAppraisalEvaluationRequest req, String managerEmail) {
        AppraisalReview review = appraisalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appraisal not found: " + id));

        User manager = userRepository.findByEmail(managerEmail).orElse(null);
        review.setReviewer(manager);

        review.setManagerRating(req.getManagerRating());
        review.setManagerFeedback(req.getManagerFeedback());
        if (req.getTechnicalScore() != null) review.setTechnicalScore(req.getTechnicalScore());
        if (req.getDeliveryScore() != null) review.setDeliveryScore(req.getDeliveryScore());
        if (req.getLeadershipScore() != null) review.setLeadershipScore(req.getLeadershipScore());

        double avg = (review.getTechnicalScore() + review.getDeliveryScore() + review.getLeadershipScore()) / 3.0;
        review.setFinalScore(Math.round(avg * 10.0) / 10.0);

        if (req.getPerformanceBand() != null) {
            review.setPerformanceBand(req.getPerformanceBand());
        } else {
            if (review.getFinalScore() >= 4.5) review.setPerformanceBand("EXCEEDS_EXPECTATIONS");
            else if (review.getFinalScore() >= 3.5) review.setPerformanceBand("MEETS_EXPECTATIONS");
            else review.setPerformanceBand("NEEDS_IMPROVEMENT");
        }

        review.setRecommendedHikePercentage(req.getRecommendedHikePercentage());
        review.setPromotionRecommended(req.isPromotionRecommended());
        review.setStatus("COMPLETED");
        review.setCompletedAt(LocalDateTime.now());

        AppraisalReview saved = appraisalRepository.save(review);
        return mapToAppraisalDTO(saved);
    }

    private GoalDTO mapToGoalDTO(Goal g) {
        String empName = (g.getEmployee().getFirstName() + " " + g.getEmployee().getLastName()).trim();
        return GoalDTO.builder()
                .id(g.getId())
                .employeeId(g.getEmployee().getId())
                .employeeName(empName)
                .employeeCode(g.getEmployee().getEmployeeCode())
                .department(g.getEmployee().getDepartment())
                .title(g.getTitle())
                .description(g.getDescription())
                .category(g.getCategory())
                .quarter(g.getQuarter())
                .progressPercentage(g.getProgressPercentage())
                .status(g.getStatus())
                .dueDate(g.getDueDate())
                .managerFeedback(g.getManagerFeedback())
                .createdAt(g.getCreatedAt())
                .build();
    }

    private AppraisalReviewDTO mapToAppraisalDTO(AppraisalReview a) {
        String empName = (a.getEmployee().getFirstName() + " " + a.getEmployee().getLastName()).trim();
        String revName = a.getReviewer() != null ?
                (a.getReviewer().getFirstName() + " " + a.getReviewer().getLastName()).trim() : "Unassigned";

        return AppraisalReviewDTO.builder()
                .id(a.getId())
                .employeeId(a.getEmployee().getId())
                .employeeName(empName)
                .employeeCode(a.getEmployee().getEmployeeCode())
                .department(a.getEmployee().getDepartment())
                .designation(a.getEmployee().getDesignation())
                .reviewerId(a.getReviewer() != null ? a.getReviewer().getId() : null)
                .reviewerName(revName)
                .cycleYear(a.getCycleYear())
                .cycleType(a.getCycleType())
                .selfRating(a.getSelfRating())
                .selfComments(a.getSelfComments())
                .managerRating(a.getManagerRating())
                .managerFeedback(a.getManagerFeedback())
                .technicalScore(a.getTechnicalScore())
                .deliveryScore(a.getDeliveryScore())
                .leadershipScore(a.getLeadershipScore())
                .finalScore(a.getFinalScore())
                .performanceBand(a.getPerformanceBand())
                .recommendedHikePercentage(a.getRecommendedHikePercentage())
                .promotionRecommended(a.isPromotionRecommended())
                .status(a.getStatus())
                .createdAt(a.getCreatedAt())
                .completedAt(a.getCompletedAt())
                .build();
    }
}
