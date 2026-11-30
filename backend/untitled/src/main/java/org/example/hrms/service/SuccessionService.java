package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.SuccessionDTOs.*;
import org.example.hrms.model.SuccessionCandidate;
import org.example.hrms.model.SuccessionPlan;
import org.example.hrms.model.User;
import org.example.hrms.repository.SuccessionPlanRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuccessionService {

    private final SuccessionPlanRepository planRepository;
    private final UserRepository userRepository;

    public List<SuccessionPlanDTO> getAllPlans() {
        return planRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public SuccessionPlanDTO createPlan(CreateSuccessionPlanRequest req) {
        User incumbent = req.getIncumbentId() != null ? userRepository.findById(req.getIncumbentId()).orElse(null) : null;

        SuccessionPlan plan = SuccessionPlan.builder()
                .criticalRoleTitle(req.getCriticalRoleTitle())
                .department(req.getDepartment())
                .currentIncumbent(incumbent)
                .benchStrength("MODERATE")
                .vacancyImpactScore(req.getVacancyImpactScore() != null ? req.getVacancyImpactScore() : 8.5)
                .emergencyInterimPlan(req.getEmergencyInterimPlan() != null ? req.getEmergencyInterimPlan() : "Interim oversight by Group VP")
                .build();

        plan = planRepository.save(plan);
        return mapToDTO(plan);
    }

    @Transactional
    public SuccessionPlanDTO addSuccessor(AddSuccessorRequest req) {
        SuccessionPlan plan = planRepository.findById(req.getPlanId())
                .orElseThrow(() -> new RuntimeException("Succession plan not found: " + req.getPlanId()));
        User candidate = userRepository.findById(req.getCandidateId())
                .orElseThrow(() -> new RuntimeException("Candidate not found: " + req.getCandidateId()));

        SuccessionCandidate sc = SuccessionCandidate.builder()
                .plan(plan)
                .candidate(candidate)
                .readinessLevel(req.getReadinessLevel() != null ? req.getReadinessLevel() : "READY_1_YEAR")
                .performanceRating("STRONG_PERFORMER")
                .flightRisk("LOW")
                .developmentNeeds(req.getDevelopmentNeeds() != null ? req.getDevelopmentNeeds() : "Executive coaching and budget P&L management.")
                .build();

        plan.getCandidates().add(sc);

        // Update bench strength
        long readyNowCount = plan.getCandidates().stream().filter(c -> "READY_NOW".equalsIgnoreCase(c.getReadinessLevel())).count();
        if (readyNowCount >= 1) {
            plan.setBenchStrength("STRONG");
        } else if (plan.getCandidates().size() > 0) {
            plan.setBenchStrength("MODERATE");
        } else {
            plan.setBenchStrength("CRITICAL_RISK");
        }

        plan = planRepository.save(plan);
        return mapToDTO(plan);
    }

    @PostConstruct
    public void seedSuccessionPlans() {
        if (planRepository.count() > 0) return;

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) return;

        User leader1 = users.get(0);
        User candidate1 = users.size() > 1 ? users.get(1) : leader1;
        User candidate2 = users.size() > 2 ? users.get(2) : leader1;

        SuccessionPlan p1 = SuccessionPlan.builder()
                .criticalRoleTitle("Chief Technology Officer (CTO)")
                .department("Engineering")
                .currentIncumbent(leader1)
                .benchStrength("STRONG")
                .vacancyImpactScore(9.8)
                .emergencyInterimPlan("VP of Engineering assumes interim architectural oversight.")
                .build();

        SuccessionCandidate sc1 = SuccessionCandidate.builder()
                .plan(p1)
                .candidate(candidate1)
                .readinessLevel("READY_NOW")
                .performanceRating("OUTSTANDING")
                .flightRisk("LOW")
                .developmentNeeds("Completed Executive Leadership & Cloud Governance certification.")
                .build();

        SuccessionCandidate sc2 = SuccessionCandidate.builder()
                .plan(p1)
                .candidate(candidate2)
                .readinessLevel("READY_1_YEAR")
                .performanceRating("STRONG_PERFORMER")
                .flightRisk("MEDIUM")
                .developmentNeeds("Needs exposure to board investor relations and strategic acquisitions.")
                .build();

        p1.setCandidates(new ArrayList<>(List.of(sc1, sc2)));

        SuccessionPlan p2 = SuccessionPlan.builder()
                .criticalRoleTitle("Lead Site Reliability Architect")
                .department("Cloud")
                .currentIncumbent(candidate1)
                .benchStrength("CRITICAL_RISK")
                .vacancyImpactScore(9.2)
                .emergencyInterimPlan("External vendor retainership SLA in place.")
                .build();

        planRepository.saveAll(List.of(p1, p2));
        log.info("Seeded critical leadership succession benches and readiness tiers.");
    }

    private SuccessionPlanDTO mapToDTO(SuccessionPlan p) {
        List<SuccessorCandidateDTO> cList = (p.getCandidates() != null ? p.getCandidates() : new ArrayList<SuccessionCandidate>())
                .stream().map(c -> SuccessorCandidateDTO.builder()
                        .id(c.getId())
                        .candidateId(c.getCandidate().getId())
                        .candidateName(c.getCandidate().getFirstName() + " " + c.getCandidate().getLastName())
                        .candidateCode(c.getCandidate().getEmployeeCode())
                        .candidateDepartment(c.getCandidate().getDepartment())
                        .currentDesignation(c.getCandidate().getDesignation())
                        .readinessLevel(c.getReadinessLevel())
                        .performanceRating(c.getPerformanceRating())
                        .flightRisk(c.getFlightRisk())
                        .developmentNeeds(c.getDevelopmentNeeds())
                        .build())
                .collect(Collectors.toList());

        return SuccessionPlanDTO.builder()
                .id(p.getId())
                .criticalRoleTitle(p.getCriticalRoleTitle())
                .department(p.getDepartment())
                .incumbentId(p.getCurrentIncumbent() != null ? p.getCurrentIncumbent().getId() : null)
                .incumbentName(p.getCurrentIncumbent() != null ? p.getCurrentIncumbent().getFirstName() + " " + p.getCurrentIncumbent().getLastName() : "Unassigned / Open")
                .incumbentCode(p.getCurrentIncumbent() != null ? p.getCurrentIncumbent().getEmployeeCode() : "")
                .benchStrength(p.getBenchStrength())
                .vacancyImpactScore(p.getVacancyImpactScore())
                .emergencyInterimPlan(p.getEmergencyInterimPlan())
                .successors(cList)
                .createdAt(p.getCreatedAt().toString())
                .build();
    }
}
