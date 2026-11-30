package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.LifecycleDTOs.OnboardEmployeeRequest;
import org.example.hrms.dto.RecruitmentDTOs.*;
import org.example.hrms.enums.Role;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.JobCandidate;
import org.example.hrms.model.JobOpening;
import org.example.hrms.model.User;
import org.example.hrms.repository.JobCandidateRepository;
import org.example.hrms.repository.JobOpeningRepository;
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
public class RecruitmentService {

    private final JobOpeningRepository jobOpeningRepository;
    private final JobCandidateRepository candidateRepository;
    private final UserRepository userRepository;
    private final LifecycleService lifecycleService;

    @PostConstruct
    public void init() {
        if (jobOpeningRepository.count() == 0) {
            seedSampleRecruitmentData();
        }
    }

    private void seedSampleRecruitmentData() {
        try {
            List<User> users = userRepository.findAll();
            if (users.isEmpty()) return;

            User hiringMgr = users.get(0);

            JobOpening j1 = JobOpening.builder()
                    .jobCode("JOB-2026-001")
                    .title("Senior Cloud & DevOps Architect")
                    .department("Cloud")
                    .employmentType("FULL_TIME")
                    .experienceLevel("LEAD")
                    .openPositions(2)
                    .minSalary(120000.0)
                    .maxSalary(160000.0)
                    .location("Bengaluru, Hybrid")
                    .description("Lead our multi-cloud Kubernetes orchestration, Terraform automation, and 24/7 reliability.")
                    .requirements("8+ years DevOps, AWS/GCP Certified, Deep Kubernetes & Helm experience.")
                    .status("ACTIVE")
                    .hiringManager(hiringMgr)
                    .createdAt(LocalDateTime.now().minusDays(20))
                    .build();

            JobOpening j2 = JobOpening.builder()
                    .jobCode("JOB-2026-002")
                    .title("Staff Angular & Spring Boot Fullstack Engineer")
                    .department("Engineering")
                    .employmentType("FULL_TIME")
                    .experienceLevel("MID_SENIOR")
                    .openPositions(3)
                    .minSalary(90000.0)
                    .maxSalary(130000.0)
                    .location("Remote / Hybrid")
                    .description("Build enterprise-grade HRMS modules with Angular 20 Standalone components and Spring Boot microservices.")
                    .requirements("5+ years Java 17+, Spring Boot, Angular, TypeScript, and MySQL optimization.")
                    .status("ACTIVE")
                    .hiringManager(hiringMgr)
                    .createdAt(LocalDateTime.now().minusDays(15))
                    .build();

            JobOpening j3 = JobOpening.builder()
                    .jobCode("JOB-2026-003")
                    .title("Enterprise Customer Success Lead")
                    .department("Customer Success")
                    .employmentType("FULL_TIME")
                    .experienceLevel("MID_SENIOR")
                    .openPositions(1)
                    .minSalary(80000.0)
                    .maxSalary(110000.0)
                    .location("Mumbai, Onsite")
                    .description("Drive client adoption, onboarding satisfaction, and quarterly business reviews.")
                    .requirements("4+ years B2B SaaS account management and SLA tracking.")
                    .status("ACTIVE")
                    .hiringManager(hiringMgr)
                    .createdAt(LocalDateTime.now().minusDays(10))
                    .build();

            jobOpeningRepository.saveAll(List.of(j1, j2, j3));

            // Seed Candidates for Kanban Pipeline
            List<JobCandidate> candidates = List.of(
                    JobCandidate.builder()
                            .jobOpening(j1)
                            .candidateName("Rohan Verma")
                            .email("rohan.verma@talent.com")
                            .phone("9811223344")
                            .currentCompany("TechNova Cloud")
                            .experienceYears(8.5)
                            .source("LINKEDIN")
                            .stage("TECH_ROUND_2")
                            .rating(5)
                            .notes("Outstanding hands-on system design test. Solved multi-region active-active cluster failover.")
                            .appliedAt(LocalDateTime.now().minusDays(8))
                            .build(),
                    JobCandidate.builder()
                            .jobOpening(j2)
                            .candidateName("Pooja Kulkarni")
                            .email("pooja.kulkarni@talent.com")
                            .phone("9822334455")
                            .currentCompany("Innovate Soft")
                            .experienceYears(6.0)
                            .source("REFERRAL")
                            .stage("OFFERED")
                            .rating(5)
                            .offeredCtc(125000.0)
                            .notes("Offer rolled out. Candidate accepted in principle; joining expected next month.")
                            .appliedAt(LocalDateTime.now().minusDays(12))
                            .build(),
                    JobCandidate.builder()
                            .jobOpening(j2)
                            .candidateName("Vikram Iyer")
                            .email("vikram.iyer@talent.com")
                            .phone("9833445566")
                            .currentCompany("Alpha Stack")
                            .experienceYears(4.0)
                            .source("CAREER_PORTAL")
                            .stage("SCREENING")
                            .rating(4)
                            .notes("Profile shortlisted for technical screening round.")
                            .appliedAt(LocalDateTime.now().minusDays(3))
                            .build(),
                    JobCandidate.builder()
                            .jobOpening(j3)
                            .candidateName("Ananya Sengupta")
                            .email("ananya.s@talent.com")
                            .phone("9844556677")
                            .currentCompany("Global Connect")
                            .experienceYears(5.5)
                            .source("LINKEDIN")
                            .stage("HR_ROUND")
                            .rating(4)
                            .notes("Final culture and compensation alignment interview scheduled.")
                            .appliedAt(LocalDateTime.now().minusDays(5))
                            .build()
            );

            candidateRepository.saveAll(candidates);
            log.info("Seeded initial job openings and candidate pipeline.");
        } catch (Exception e) {
            log.warn("Failed to seed recruitment data: {}", e.getMessage());
        }
    }

    // ==========================================
    // JOB OPENINGS
    // ==========================================
    public List<JobOpeningDTO> getAllJobOpenings(String status, String department) {
        List<JobOpening> list;
        if (department != null && !department.isBlank() && !department.equalsIgnoreCase("ALL")) {
            list = jobOpeningRepository.findByDepartmentOrderByCreatedAtDesc(department.trim());
        } else if (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) {
            list = jobOpeningRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase().trim());
        } else {
            list = jobOpeningRepository.findAllByOrderByCreatedAtDesc();
        }
        return list.stream().map(this::mapToJobDTO).collect(Collectors.toList());
    }

    @Transactional
    public JobOpeningDTO createJobOpening(CreateJobOpeningRequest req, String hrEmail) {
        User hr = userRepository.findByEmail(hrEmail).orElse(null);
        long count = jobOpeningRepository.count() + 1;
        String jobCode = String.format("JOB-2026-%03d", count);

        User mgr = null;
        if (req.getHiringManagerId() != null) {
            mgr = userRepository.findById(req.getHiringManagerId()).orElse(null);
        } else {
            mgr = hr;
        }

        JobOpening job = JobOpening.builder()
                .jobCode(jobCode)
                .title(req.getTitle().trim())
                .department(req.getDepartment() != null ? req.getDepartment().trim() : "Engineering")
                .employmentType(req.getEmploymentType() != null ? req.getEmploymentType() : "FULL_TIME")
                .experienceLevel(req.getExperienceLevel() != null ? req.getExperienceLevel() : "MID_SENIOR")
                .openPositions(req.getOpenPositions() > 0 ? req.getOpenPositions() : 1)
                .minSalary(req.getMinSalary())
                .maxSalary(req.getMaxSalary())
                .location(req.getLocation() != null ? req.getLocation() : "Bengaluru, Hybrid")
                .description(req.getDescription())
                .requirements(req.getRequirements())
                .status("ACTIVE")
                .hiringManager(mgr)
                .createdAt(LocalDateTime.now())
                .build();

        JobOpening saved = jobOpeningRepository.save(job);
        return mapToJobDTO(saved);
    }

    @Transactional
    public JobOpeningDTO updateJobStatus(Long id, String status) {
        JobOpening job = jobOpeningRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job opening not found: " + id));
        job.setStatus(status.toUpperCase().trim());
        job.setUpdatedAt(LocalDateTime.now());
        return mapToJobDTO(jobOpeningRepository.save(job));
    }

    // ==========================================
    // CANDIDATE PIPELINE (KANBAN)
    // ==========================================
    public List<CandidateDTO> getAllCandidates(String stage) {
        List<JobCandidate> list;
        if (stage != null && !stage.isBlank() && !stage.equalsIgnoreCase("ALL")) {
            list = candidateRepository.findByStageOrderByAppliedAtDesc(stage.toUpperCase().trim());
        } else {
            list = candidateRepository.findAllByOrderByAppliedAtDesc();
        }
        return list.stream().map(this::mapToCandidateDTO).collect(Collectors.toList());
    }

    @Transactional
    public CandidateDTO createCandidate(CreateCandidateRequest req) {
        JobOpening job = jobOpeningRepository.findById(req.getJobOpeningId())
                .orElseThrow(() -> new ResourceNotFoundException("Job opening not found: " + req.getJobOpeningId()));

        JobCandidate candidate = JobCandidate.builder()
                .jobOpening(job)
                .candidateName(req.getCandidateName().trim())
                .email(req.getEmail().trim().toLowerCase())
                .phone(req.getPhone().trim())
                .currentCompany(req.getCurrentCompany())
                .experienceYears(req.getExperienceYears() != null ? req.getExperienceYears() : 2.0)
                .source(req.getSource() != null ? req.getSource().toUpperCase() : "CAREER_PORTAL")
                .stage("APPLIED")
                .rating(3)
                .notes(req.getNotes())
                .appliedAt(LocalDateTime.now())
                .build();

        JobCandidate saved = candidateRepository.save(candidate);
        return mapToCandidateDTO(saved);
    }

    @Transactional
    public CandidateDTO updateCandidateStage(Long id, UpdateCandidateStageRequest req) {
        JobCandidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + id));

        if (req.getStage() != null && !req.getStage().isBlank()) {
            candidate.setStage(req.getStage().toUpperCase().trim());
        }
        if (req.getRating() > 0) {
            candidate.setRating(req.getRating());
        }
        if (req.getNotes() != null) {
            candidate.setNotes(req.getNotes());
        }
        if (req.getOfferedCtc() != null) {
            candidate.setOfferedCtc(req.getOfferedCtc());
        }

        candidate.setUpdatedAt(LocalDateTime.now());
        JobCandidate saved = candidateRepository.save(candidate);
        return mapToCandidateDTO(saved);
    }

    // ==========================================
    // 1-CLICK HIRE & ONBOARD CANDIDATE
    // ==========================================
    @Transactional
    public User hireAndOnboardCandidate(Long candidateId, String hrEmail) {
        JobCandidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + candidateId));

        candidate.setStage("HIRED");
        candidateRepository.save(candidate);

        // Split name into First & Last
        String[] parts = candidate.getCandidateName().split("\\s+", 2);
        String firstName = parts[0];
        String lastName = parts.length > 1 ? parts[1] : "Candidate";

        JobOpening job = candidate.getJobOpening();

        OnboardEmployeeRequest onboardReq = OnboardEmployeeRequest.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(candidate.getEmail())
                .phone(candidate.getPhone())
                .department(job.getDepartment())
                .designation(job.getTitle())
                .role(Role.EMPLOYEE)
                .managerId(job.getHiringManager() != null ? job.getHiringManager().getId() : null)
                .salary(candidate.getOfferedCtc() != null ? candidate.getOfferedCtc() : job.getMinSalary())
                .dateOfJoining(LocalDate.now())
                .dateOfBirth(LocalDate.of(1996, 6, 15))
                .password("Admin@123")
                .build();

        return lifecycleService.onboardEmployee(onboardReq, hrEmail);
    }

    private JobOpeningDTO mapToJobDTO(JobOpening j) {
        String mgrName = j.getHiringManager() != null ?
                (j.getHiringManager().getFirstName() + " " + j.getHiringManager().getLastName()).trim() : "Unassigned";

        int count = candidateRepository.findByJobOpeningIdOrderByAppliedAtDesc(j.getId()).size();

        return JobOpeningDTO.builder()
                .id(j.getId())
                .jobCode(j.getJobCode())
                .title(j.getTitle())
                .department(j.getDepartment())
                .employmentType(j.getEmploymentType())
                .experienceLevel(j.getExperienceLevel())
                .openPositions(j.getOpenPositions())
                .minSalary(j.getMinSalary())
                .maxSalary(j.getMaxSalary())
                .location(j.getLocation())
                .description(j.getDescription())
                .requirements(j.getRequirements())
                .status(j.getStatus())
                .hiringManagerId(j.getHiringManager() != null ? j.getHiringManager().getId() : null)
                .hiringManagerName(mgrName)
                .candidateCount(count)
                .createdAt(j.getCreatedAt())
                .build();
    }

    private CandidateDTO mapToCandidateDTO(JobCandidate c) {
        return CandidateDTO.builder()
                .id(c.getId())
                .jobOpeningId(c.getJobOpening().getId())
                .jobTitle(c.getJobOpening().getTitle())
                .jobDepartment(c.getJobOpening().getDepartment())
                .candidateName(c.getCandidateName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .currentCompany(c.getCurrentCompany())
                .experienceYears(c.getExperienceYears())
                .resumeUrl(c.getResumeUrl())
                .source(c.getSource())
                .stage(c.getStage())
                .rating(c.getRating())
                .notes(c.getNotes())
                .offeredCtc(c.getOfferedCtc())
                .appliedAt(c.getAppliedAt())
                .build();
    }
}
