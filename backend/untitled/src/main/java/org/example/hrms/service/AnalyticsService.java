package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.AnalyticsDTOs.*;
import org.example.hrms.model.*;
import org.example.hrms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final UserRepository userRepository;
    private final PayrollRecordRepository payrollRepository;
    private final EmployeeExitRepository exitRepository;
    private final JobOpeningRepository jobOpeningRepository;
    private final JobCandidateRepository candidateRepository;
    private final CompanyAnnouncementRepository announcementRepository;

    @PostConstruct
    public void init() {
        if (announcementRepository.count() == 0) {
            seedSampleAnnouncements();
        }
    }

    private void seedSampleAnnouncements() {
        try {
            List<User> users = userRepository.findAll();
            User hrAuthor = users.isEmpty() ? null : users.get(1);

            List<CompanyAnnouncement> list = List.of(
                    CompanyAnnouncement.builder()
                            .title("Annual Leave Carryover & Year-End Encashment Policy 2026")
                            .content("Employees may carry forward up to 8 unused Paid Leaves (PL) into calendar year 2027. Any excess balances beyond 8 will be automatically encashed in the December 2026 payroll run.")
                            .category("POLICY_UPDATE")
                            .priority("HIGH")
                            .targetDepartment("ALL")
                            .pinned(true)
                            .author(hrAuthor)
                            .publishedAt(LocalDateTime.now().minusDays(5))
                            .expiresAt(LocalDate.now().plusMonths(2))
                            .build(),
                    CompanyAnnouncement.builder()
                            .title("Corporate Group Medical Health Insurance Open Enrollment")
                            .content("The annual insurance renewal window is now live. Employees can add dependents (spouse, children, dependent parents) with enhanced ₹10 Lakh sum insured on the Insurance portal by Nov 30.")
                            .category("GENERAL")
                            .priority("NORMAL")
                            .targetDepartment("ALL")
                            .pinned(true)
                            .author(hrAuthor)
                            .publishedAt(LocalDateTime.now().minusDays(3))
                            .expiresAt(LocalDate.now().plusDays(10))
                            .build(),
                    CompanyAnnouncement.builder()
                            .title("Q4 All-Hands Town Hall & Annual Engineering Excellence Awards")
                            .content("Join our executive leadership team this Friday at 4:00 PM for the Q4 company town hall, product roadmap reveals, and Q3 Star Performer award celebrations!")
                            .category("CELEBRATION")
                            .priority("NORMAL")
                            .targetDepartment("ALL")
                            .pinned(false)
                            .author(hrAuthor)
                            .publishedAt(LocalDateTime.now().minusDays(1))
                            .expiresAt(LocalDate.now().plusDays(7))
                            .build()
            );

            announcementRepository.saveAll(list);
            log.info("Seeded initial company announcements and policies.");
        } catch (Exception e) {
            log.warn("Failed to seed announcements: {}", e.getMessage());
        }
    }

    // ==========================================
    // 1. EXECUTIVE PEOPLE ANALYTICS
    // ==========================================
    public ExecutiveDashboardDTO getExecutiveDashboard() {
        List<User> allUsers = userRepository.findAll();
        long totalHeadcount = allUsers.size();
        long activeStaff = allUsers.stream().filter(u -> Boolean.TRUE.equals(u.getActive())).count();
        long separatedStaff = totalHeadcount - activeStaff;
        double retentionRate = totalHeadcount > 0 ? (activeStaff * 100.0 / totalHeadcount) : 100.0;
        retentionRate = Math.round(retentionRate * 10.0) / 10.0;

        // Department breakdown
        Map<String, List<User>> deptMap = allUsers.stream()
                .filter(u -> u.getDepartment() != null && !u.getDepartment().isBlank())
                .collect(Collectors.groupingBy(User::getDepartment));

        List<DepartmentAnalyticsDTO> deptList = new ArrayList<>();
        double totalCompanyPayroll = 0.0;

        for (Map.Entry<String, List<User>> entry : deptMap.entrySet()) {
            List<User> emps = entry.getValue();
            long count = emps.size();
            double deptSalary = emps.stream().mapToDouble(u -> u.getSalary() != null ? u.getSalary() : 0.0).sum();
            double avgSalary = count > 0 ? (deptSalary / count) : 0.0;
            double share = totalHeadcount > 0 ? (count * 100.0 / totalHeadcount) : 0.0;

            totalCompanyPayroll += deptSalary;

            deptList.add(DepartmentAnalyticsDTO.builder()
                    .department(entry.getKey())
                    .headcount(count)
                    .totalSalary(Math.round(deptSalary))
                    .averageSalary(Math.round(avgSalary))
                    .workforcePercentage(Math.round(share * 10.0) / 10.0)
                    .build());
        }

        deptList.sort(Comparator.comparingLong(DepartmentAnalyticsDTO::getHeadcount).reversed());

        double avgCompanySalary = totalHeadcount > 0 ? (totalCompanyPayroll / totalHeadcount) : 0.0;

        // Recruitment & Talent Acquisition pipeline metrics
        long openJobs = jobOpeningRepository.findByStatusOrderByCreatedAtDesc("ACTIVE").size();
        long candidatesInPipeline = candidateRepository.count();

        // Attrition analysis
        List<EmployeeExit> exits = exitRepository.findAll();
        long totalExits = exits.size();
        double turnoverRate = totalHeadcount > 0 ? (totalExits * 100.0 / totalHeadcount) : 0.0;

        Map<String, Long> reasonsCount = exits.stream()
                .filter(e -> e.getReason() != null)
                .collect(Collectors.groupingBy(EmployeeExit::getReason, Collectors.counting()));

        List<ReasonCountDTO> reasonDTOs = reasonsCount.entrySet().stream()
                .map(e -> ReasonCountDTO.builder().reason(e.getKey()).count(e.getValue()).build())
                .sorted(Comparator.comparingLong(ReasonCountDTO::getCount).reversed())
                .collect(Collectors.toList());

        AttritionAnalyticsDTO attrition = AttritionAnalyticsDTO.builder()
                .turnoverRatePercentage(Math.round(turnoverRate * 10.0) / 10.0)
                .totalExits(totalExits)
                .averageNoticePeriodDays(30.0)
                .topExitReasons(reasonDTOs)
                .build();

        return ExecutiveDashboardDTO.builder()
                .totalHeadcount(totalHeadcount)
                .activeStaff(activeStaff)
                .separatedStaff(separatedStaff)
                .monthlyPayrollDisbursed(Math.round(totalCompanyPayroll))
                .averageSalary(Math.round(avgCompanySalary))
                .openJobRequisitions(openJobs)
                .candidatesInPipeline(candidatesInPipeline)
                .retentionRatePercentage(retentionRate)
                .departmentBreakdown(deptList)
                .attritionAnalytics(attrition)
                .build();
    }

    // ==========================================
    // 2. STATUTORY TAX & COMPLIANCE ENGINE
    // ==========================================
    public StatutoryReportDTO getStatutoryComplianceReport(int month, int year) {
        List<PayrollRecord> records = payrollRepository.findByMonthAndYearOrderByGrossSalaryDesc(month, year);

        double totalGross = 0.0;
        double totalEmployeePf = 0.0;
        double totalEmployerPf = 0.0;
        double totalPt = 0.0;
        double totalTds = 0.0;

        List<StatutoryRowDTO> rows = new ArrayList<>();

        for (PayrollRecord p : records) {
            double gross = p.getGrossSalary() != null ? p.getGrossSalary() : 0.0;
            double basic = p.getBasicPay() != null ? p.getBasicPay() : (gross * 0.5);
            double pf = p.getPfDeduction() != null ? p.getPfDeduction() : (basic * 0.12);
            double employerPf = pf; // Matching 12% contribution
            double pt = p.getProfessionalTax() != null ? p.getProfessionalTax() : 200.0;
            double tds = p.getTaxDeduction() != null ? p.getTaxDeduction() :
                    (p.getTotalDeductions() != null ? Math.max(0.0, p.getTotalDeductions() - pf - pt) : 0.0);
            double net = p.getNetSalary() != null ? p.getNetSalary() : (gross - (pf + pt + tds));

            totalGross += gross;
            totalEmployeePf += pf;
            totalEmployerPf += employerPf;
            totalPt += pt;
            totalTds += tds;

            String empName = (p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName()).trim();
            rows.add(StatutoryRowDTO.builder()
                    .employeeCode(p.getEmployee().getEmployeeCode())
                    .employeeName(empName)
                    .department(p.getEmployee().getDepartment())
                    .grossSalary(gross)
                    .basicPay(basic)
                    .pfDeduction(pf)
                    .employerPf(employerPf)
                    .professionalTax(pt)
                    .tdsDeduction(tds)
                    .netDisbursed(net)
                    .build());
        }

        double totalCompliance = totalEmployeePf + totalEmployerPf + totalPt + totalTds;

        return StatutoryReportDTO.builder()
                .month(month)
                .year(year)
                .coveredEmployeesCount(records.size())
                .totalGrossSalary(Math.round(totalGross * 100.0) / 100.0)
                .totalEmployeePf(Math.round(totalEmployeePf * 100.0) / 100.0)
                .totalEmployerPf(Math.round(totalEmployerPf * 100.0) / 100.0)
                .totalProfessionalTax(Math.round(totalPt * 100.0) / 100.0)
                .totalTds(Math.round(totalTds * 100.0) / 100.0)
                .totalComplianceRemittance(Math.round(totalCompliance * 100.0) / 100.0)
                .records(rows)
                .build();
    }

    // ==========================================
    // 3. ANNOUNCEMENTS & BROADCASTS
    // ==========================================
    public List<AnnouncementDTO> getAllAnnouncements() {
        if (announcementRepository.count() == 0) {
            announcementRepository.saveAll(List.of(
                    CompanyAnnouncement.builder()
                            .title("Quarterly All-Hands Townhall & Innovation Awards")
                            .content("Join us this Friday at 4:00 PM IST for our Global Quarterly Townhall! Executive leadership address, Q3 financial milestones, team promotions, and Star Performer Awards. Refreshments served in all branch cafeterias.")
                            .category("CELEBRATION")
                            .priority("HIGH")
                            .targetDepartment("ALL")
                            .pinned(true)
                            .publishedAt(LocalDateTime.now().minusDays(1))
                            .build(),
                    CompanyAnnouncement.builder()
                            .title("New Comprehensive Family Health Insurance & Telemedicine Policy")
                            .content("We are thrilled to roll out our upgraded group medical coverage with cashless hospitalization across 10,000+ network hospitals, zero copay on parents' OPD, and free 24/7 mental wellness sessions.")
                            .category("POLICY_UPDATE")
                            .priority("NORMAL")
                            .targetDepartment("ALL")
                            .pinned(true)
                            .publishedAt(LocalDateTime.now().minusDays(3))
                            .build(),
                    CompanyAnnouncement.builder()
                            .title("Annual Tech Hackathon 2026: AI & Enterprise Cloud")
                            .content("Registrations are now open for our flagship 48-hour engineering hackathon! Form teams up to 4 members. Total prize pool: ₹5,00,000 + fast-track patent sponsorships. Register your squad today.")
                            .category("GENERAL")
                            .priority("NORMAL")
                            .targetDepartment("ALL")
                            .pinned(false)
                            .publishedAt(LocalDateTime.now().minusDays(5))
                            .build()
            ));
        }
        return announcementRepository.findAllByOrderByPinnedDescPublishedAtDesc()
                .stream().map(this::mapToAnnouncementDTO).collect(Collectors.toList());
    }

    @Transactional
    public AnnouncementDTO createAnnouncement(CreateAnnouncementRequest req, String hrEmail) {
        User author = userRepository.findByEmail(hrEmail).orElse(null);

        CompanyAnnouncement a = CompanyAnnouncement.builder()
                .title(req.getTitle().trim())
                .content(req.getContent().trim())
                .category(req.getCategory() != null ? req.getCategory().toUpperCase().trim() : "GENERAL")
                .priority(req.getPriority() != null ? req.getPriority().toUpperCase().trim() : "NORMAL")
                .targetDepartment(req.getTargetDepartment() != null ? req.getTargetDepartment().trim() : "ALL")
                .pinned(req.isPinned())
                .author(author)
                .publishedAt(LocalDateTime.now())
                .expiresAt(req.getExpiresAt())
                .build();

        CompanyAnnouncement saved = announcementRepository.save(a);
        return mapToAnnouncementDTO(saved);
    }

    @Transactional
    public void deleteAnnouncement(Long id) {
        announcementRepository.deleteById(id);
    }

    private AnnouncementDTO mapToAnnouncementDTO(CompanyAnnouncement a) {
        String authName = a.getAuthor() != null ?
                (a.getAuthor().getFirstName() + " " + a.getAuthor().getLastName()).trim() : "People Operations";

        return AnnouncementDTO.builder()
                .id(a.getId())
                .title(a.getTitle())
                .content(a.getContent())
                .category(a.getCategory())
                .priority(a.getPriority())
                .targetDepartment(a.getTargetDepartment())
                .authorName(authName)
                .pinned(a.isPinned())
                .publishedAt(a.getPublishedAt())
                .expiresAt(a.getExpiresAt())
                .build();
    }
}
