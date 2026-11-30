package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.CompensationDTOs.*;
import org.example.hrms.model.AppraisalReview;
import org.example.hrms.model.SalaryGrade;
import org.example.hrms.model.User;
import org.example.hrms.repository.AppraisalReviewRepository;
import org.example.hrms.repository.SalaryGradeRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompensationService {

    private final SalaryGradeRepository salaryGradeRepository;
    private final UserRepository userRepository;
    private final AppraisalReviewRepository appraisalReviewRepository;
    private final NotificationService notificationService;

    public List<SalaryGradeDTO> getSalaryGrades() {
        return salaryGradeRepository.findAllByOrderByMinSalaryAsc().stream()
                .map(this::mapToGradeDTO)
                .collect(Collectors.toList());
    }

    public List<CompaRatioEmployeeDTO> getCompaRatioMatrix(String department, String equityFilter) {
        List<User> users = (department != null && !department.isBlank() && !department.equalsIgnoreCase("ALL"))
                ? userRepository.findByDepartmentIgnoreCase(department)
                : userRepository.findAll();

        List<SalaryGrade> grades = salaryGradeRepository.findAllByOrderByMinSalaryAsc();
        List<CompaRatioEmployeeDTO> result = new ArrayList<>();

        for (User u : users) {
            Double salary = u.getSalary() != null ? u.getSalary() : 60000.0;
            SalaryGrade grade = resolveGradeForSalary(salary, grades);

            Double midpoint = grade.getMidSalary();
            double compaRatio = (salary / midpoint) * 100.0;
            compaRatio = Math.round(compaRatio * 10.0) / 10.0;

            String status;
            if (compaRatio < 85.0) {
                status = "UNDERPAID_CRITICAL";
            } else if (compaRatio <= 115.0) {
                status = "BALANCED";
            } else {
                status = "OVERPAID";
            }

            // Appraisal score check
            List<AppraisalReview> reviews = appraisalReviewRepository.findByEmployeeIdOrderByCycleYearDesc(u.getId());
            Double score = 80.0;
            String band = "STRONG_PERFORMER";
            if (!reviews.isEmpty()) {
                AppraisalReview rev = reviews.get(0);
                score = rev.getFinalScore() != null ? rev.getFinalScore() : 82.0;
                band = rev.getPerformanceBand() != null ? rev.getPerformanceBand() : "STRONG_PERFORMER";
            }

            String flightRisk = "LOW";
            if ("UNDERPAID_CRITICAL".equals(status) && score >= 80.0) {
                flightRisk = "HIGH";
            } else if ("UNDERPAID_CRITICAL".equals(status) || score >= 90.0) {
                flightRisk = "MEDIUM";
            }

            Double recommendedAdj = 0.0;
            if ("UNDERPAID_CRITICAL".equals(status)) {
                recommendedAdj = Math.round((midpoint * 0.90 - salary) * 100.0) / 100.0;
            }

            if (equityFilter != null && !equityFilter.isBlank() && !equityFilter.equalsIgnoreCase("ALL")) {
                if (!equityFilter.equalsIgnoreCase(status)) continue;
            }

            result.add(CompaRatioEmployeeDTO.builder()
                    .employeeId(u.getId())
                    .fullName(u.getFirstName() + " " + u.getLastName())
                    .employeeCode(u.getEmployeeCode())
                    .department(u.getDepartment())
                    .designation(u.getDesignation())
                    .salary(salary)
                    .gradeCode(grade.getGradeCode())
                    .gradeName(grade.getGradeName())
                    .gradeMidpoint(midpoint)
                    .compaRatio(compaRatio)
                    .equityStatus(status)
                    .appraisalBand(band)
                    .appraisalScore(score)
                    .recommendedAdjustment(recommendedAdj)
                    .flightRiskLevel(flightRisk)
                    .build());
        }

        return result;
    }

    public MeritCycleDTO getMeritCycle(String department) {
        String dept = (department != null && !department.isBlank()) ? department : "Engineering";
        List<CompaRatioEmployeeDTO> employees = getCompaRatioMatrix(dept, "ALL");

        double totalSalary = employees.stream().mapToDouble(CompaRatioEmployeeDTO::getSalary).sum();
        double poolPercentage = 8.5; // standard 8.5% merit hike pool
        double poolAmount = (totalSalary * poolPercentage) / 100.0;

        return MeritCycleDTO.builder()
                .department(dept)
                .eligibleEmployees(employees.size())
                .totalCurrentSalary(totalSalary)
                .allocatedPoolPercentage(poolPercentage)
                .poolBudgetAmount(Math.round(poolAmount * 100.0) / 100.0)
                .plannedHikesTotal(0.0)
                .remainingBudget(Math.round(poolAmount * 100.0) / 100.0)
                .employees(employees)
                .build();
    }

    @Transactional
    public CompaRatioEmployeeDTO allocateHike(AllocateHikeRequest req, String managerEmail) {
        User employee = userRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found: " + req.getEmployeeId()));

        double oldSalary = employee.getSalary() != null ? employee.getSalary() : 60000.0;
        double hikePercent = req.getHikePercentage() != null ? req.getHikePercentage() : 10.0;
        double newSalary = oldSalary + (oldSalary * (hikePercent / 100.0));
        newSalary = Math.round(newSalary * 100.0) / 100.0;

        employee.setSalary(newSalary);
        User savedEmp = userRepository.save(employee);
        final Long empId = savedEmp.getId();

        notificationService.notify(
                savedEmp,
                "Compensation Revision Approved",
                "Congratulations! Your monthly salary has been revised by " + hikePercent + "% to ₹" + newSalary + " effective this cycle.",
                "PAYROLL",
                "/my-payslips"
        );

        List<CompaRatioEmployeeDTO> updated = getCompaRatioMatrix(savedEmp.getDepartment(), "ALL");
        return updated.stream().filter(e -> e.getEmployeeId().equals(empId)).findFirst().orElse(null);
    }

    private SalaryGrade resolveGradeForSalary(Double salary, List<SalaryGrade> grades) {
        if (grades.isEmpty()) {
            return SalaryGrade.builder().gradeCode("L2").gradeName("Mid-Level Professional").minSalary(55000.0).midSalary(75000.0).maxSalary(95000.0).build();
        }
        for (SalaryGrade g : grades) {
            if (salary >= g.getMinSalary() && salary <= g.getMaxSalary()) {
                return g;
            }
        }
        if (salary < grades.get(0).getMinSalary()) {
            return grades.get(0);
        }
        return grades.get(grades.size() - 1);
    }

    @PostConstruct
    public void seedSalaryGrades() {
        if (salaryGradeRepository.count() > 0) return;

        List<SalaryGrade> grades = List.of(
                SalaryGrade.builder().gradeCode("L1").gradeName("Associate / Graduate").minSalary(30000.0).midSalary(45000.0).maxSalary(55000.0).experienceYearsMin(0.0).experienceYearsMax(2.0).description("Entry-level staff and trainees").build(),
                SalaryGrade.builder().gradeCode("L2").gradeName("Mid-Level Professional").minSalary(55000.0).midSalary(75000.0).maxSalary(95000.0).experienceYearsMin(2.0).experienceYearsMax(5.0).description("Independent individual contributors").build(),
                SalaryGrade.builder().gradeCode("L3").gradeName("Senior Professional").minSalary(95000.0).midSalary(135000.0).maxSalary(175000.0).experienceYearsMin(5.0).experienceYearsMax(8.0).description("Subject matter experts and leads").build(),
                SalaryGrade.builder().gradeCode("L4").gradeName("Lead / Staff Architect").minSalary(175000.0).midSalary(230000.0).maxSalary(290000.0).experienceYearsMin(8.0).experienceYearsMax(12.0).description("Technical and functional leaders").build(),
                SalaryGrade.builder().gradeCode("L5").gradeName("Principal / Group Manager").minSalary(290000.0).midSalary(370000.0).maxSalary(460000.0).experienceYearsMin(12.0).experienceYearsMax(16.0).description("Department and practice heads").build(),
                SalaryGrade.builder().gradeCode("L6").gradeName("Executive Director / VP").minSalary(460000.0).midSalary(620000.0).maxSalary(850000.0).experienceYearsMin(16.0).experienceYearsMax(25.0).description("Senior executive leadership").build()
        );

        salaryGradeRepository.saveAll(grades);
        log.info("Seeded L1-L6 benchmark salary grades.");
    }

    private SalaryGradeDTO mapToGradeDTO(SalaryGrade g) {
        return SalaryGradeDTO.builder()
                .id(g.getId())
                .gradeCode(g.getGradeCode())
                .gradeName(g.getGradeName())
                .minSalary(g.getMinSalary())
                .midSalary(g.getMidSalary())
                .maxSalary(g.getMaxSalary())
                .experienceYearsMin(g.getExperienceYearsMin())
                .experienceYearsMax(g.getExperienceYearsMax())
                .description(g.getDescription())
                .build();
    }
}
