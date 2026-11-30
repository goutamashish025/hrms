package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.FinanceDTOs.*;
import org.example.hrms.dto.LetterDTOs.GenerateLetterRequest;
import org.example.hrms.dto.LetterDTOs.OfficialLetterDTO;
import org.example.hrms.dto.PayrollDTOs.PayrollResponseDTO;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.PayrollRecord;
import org.example.hrms.model.PayrollStatus;
import org.example.hrms.model.SalaryIncrement;
import org.example.hrms.model.User;
import org.example.hrms.repository.PayrollRecordRepository;
import org.example.hrms.repository.SalaryIncrementRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SalaryIncrementService {

    private final SalaryIncrementRepository salaryIncrementRepository;
    private final UserRepository userRepository;
    private final PayrollRecordRepository payrollRecordRepository;
    private final LetterService letterService;
    private final PayrollService payrollService;

    @Transactional
    public SalaryIncrementDTO giveSalaryRaise(GiveSalaryRaiseRequest req, String adminEmail) {
        User employee = userRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + req.getEmployeeId()));
        User admin = userRepository.findByEmail(adminEmail).orElse(null);

        Double previousSalary = employee.getSalary() != null && employee.getSalary() > 0 ? employee.getSalary() : 50000.0;
        Double revisedSalary = req.getRevisedSalary();
        if (revisedSalary == null || revisedSalary <= 0) {
            throw new IllegalArgumentException("Revised salary must be greater than zero");
        }

        LocalDate effectiveDate = req.getEffectiveDate() != null ? req.getEffectiveDate() : LocalDate.of(2026, 10, 1);
        int effMonth = effectiveDate.getMonthValue();
        int effYear = effectiveDate.getYear();

        Double hikeAmount = revisedSalary - previousSalary;
        Double hikePercentage = previousSalary > 0 ? Math.round((hikeAmount / previousSalary) * 1000.0) / 10.0 : 0.0;

        String reason = req.getReason() != null && !req.getReason().isBlank() ? req.getReason() : "Annual Merit & Performance Hike";
        String revisedDesig = req.getRevisedDesignation() != null && !req.getRevisedDesignation().isBlank()
                ? req.getRevisedDesignation() : employee.getDesignation();

        // 1. Update Employee Profile
        employee.setSalary(revisedSalary);
        if (revisedDesig != null) {
            employee.setDesignation(revisedDesig);
        }
        userRepository.save(employee);

        // 2. Generate Official Letter if requested
        String letterRef = null;
        if (Boolean.TRUE.equals(req.getGenerateLetter())) {
            try {
                GenerateLetterRequest letterReq = new GenerateLetterRequest();
                letterReq.setEmployeeId(employee.getId());
                letterReq.setLetterType("COMPENSATION_HIKE");
                letterReq.setRevisedSalary(revisedSalary);
                letterReq.setRevisedDesignation(revisedDesig);
                letterReq.setEffectiveDate(effectiveDate);
                letterReq.setNotes(reason);

                OfficialLetterDTO letterDTO = letterService.generateOfficialLetter(letterReq, adminEmail);
                letterRef = letterDTO.getReferenceNumber();
            } catch (Exception e) {
                log.error("Failed to generate official hike letter: {}", e.getMessage());
            }
        }

        // 3. Save SalaryIncrement Record
        SalaryIncrement increment = SalaryIncrement.builder()
                .employee(employee)
                .previousSalary(previousSalary)
                .revisedSalary(revisedSalary)
                .hikeAmount(hikeAmount)
                .hikePercentage(hikePercentage)
                .effectiveDate(effectiveDate)
                .effectiveMonth(effMonth)
                .effectiveYear(effYear)
                .reason(reason)
                .revisedDesignation(revisedDesig)
                .letterReference(letterRef)
                .approvedBy(admin)
                .build();

        increment = salaryIncrementRepository.save(increment);

        // 4. Update / Create Payroll for months >= effective month to reflect hiked salary
        adjustRetroactivePayrolls(employee, previousSalary, revisedSalary, effMonth, effYear);

        return mapToDTO(increment);
    }

    private void adjustRetroactivePayrolls(User employee, Double previousSalary, Double revisedSalary, int effMonth, int effYear) {
        // e.g. for year 2026:
        // Month < effMonth (e.g. Sept=9) -> ensure record exists with previousSalary
        // Month >= effMonth (e.g. Oct=10, Nov=11) -> ensure record exists with revisedSalary!
        int targetYear = effYear;

        // Ensure previous month (e.g. September) payslip exists with pre-hike salary if before October
        if (effMonth > 1) {
            int preMonth = effMonth - 1;
            createOrUpdatePayrollForMonth(employee, preMonth, targetYear, previousSalary, PayrollStatus.PAID, "Pre-hike regular salary");
        }

        // Ensure effective month (e.g. October) payslip exists with hiked salary
        createOrUpdatePayrollForMonth(employee, effMonth, targetYear, revisedSalary, PayrollStatus.PAID, "Hiked salary effective from " + YearMonth.of(targetYear, effMonth));

        // Ensure current month (November 2026) payslip exists with hiked salary
        int currentMonth = 11;
        if (currentMonth >= effMonth && currentMonth != effMonth) {
            createOrUpdatePayrollForMonth(employee, currentMonth, targetYear, revisedSalary, PayrollStatus.PROCESSED, "Current month cycle (Hiked CTC)");
        }
    }

    private void createOrUpdatePayrollForMonth(User emp, int month, int year, double gross, PayrollStatus status, String notes) {
        double basic = Math.round(gross * 0.50);
        double hra = Math.round(gross * 0.20);
        double special = Math.round(gross * 0.20);
        double conveyance = Math.round(gross - (basic + hra + special));

        double pf = Math.round(basic * 0.12);
        double pt = 200.0;
        double tax = gross > 80000 ? Math.round((gross - 50000) * 0.10) : 0.0;
        double totalDeductions = Math.round(pf + pt + tax);
        double netSalary = Math.round(gross - totalDeductions);

        YearMonth ym = YearMonth.of(year, month);
        LocalDate paymentDate = ym.atEndOfMonth();

        PayrollRecord record = payrollRecordRepository.findByEmployeeAndMonthAndYear(emp, month, year)
                .orElse(PayrollRecord.builder()
                        .employee(emp)
                        .month(month)
                        .year(year)
                        .build());

        record.setBasicPay(basic);
        record.setHra(hra);
        record.setSpecialAllowance(special);
        record.setConveyanceAllowance(conveyance);
        record.setGrossSalary(gross);
        record.setPfDeduction(pf);
        record.setProfessionalTax(pt);
        record.setTaxDeduction(tax);
        record.setLossOfPayDays(0);
        record.setLossOfPayAmount(0.0);
        record.setTotalDeductions(totalDeductions);
        record.setNetSalary(netSalary);
        record.setStatus(status);
        record.setPaymentDate(paymentDate);
        record.setProcessedAt(LocalDateTime.now());
        record.setNotes(notes);

        payrollRecordRepository.save(record);
    }

    @Transactional(readOnly = true)
    public MyFinanceSummaryDTO getMyFinanceSummary(String email) {
        User employee = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        Double grossMonthly = employee.getSalary() != null && employee.getSalary() > 0 ? employee.getSalary() : 65000.0;

        // Breakdown formulas
        double basic = Math.round(grossMonthly * 0.50);
        double hra = Math.round(grossMonthly * 0.20);
        double special = Math.round(grossMonthly * 0.20);
        double conveyance = Math.round(grossMonthly - (basic + hra + special));

        double pf = Math.round(basic * 0.12);
        double pt = 200.0;
        double tax = grossMonthly > 80000 ? Math.round((grossMonthly - 50000) * 0.10) : 0.0;
        double totalDeductions = Math.round(pf + pt + tax);
        double netMonthly = Math.round(grossMonthly - totalDeductions);

        double annualCtc = Math.round(grossMonthly * 12);
        double annualTakeHome = Math.round(netMonthly * 12);

        // Tax estimates (Standard deduction 50k, 80C PF savings)
        double annualPf = pf * 12;
        double stdDeduction = 50000.0;
        double taxableIncome = Math.max(0, annualCtc - stdDeduction - annualPf);
        double projectedAnnualTax = tax * 12;

        // Salary increments history
        List<SalaryIncrement> increments = salaryIncrementRepository.findByEmployeeOrderByEffectiveDateDesc(employee);
        List<SalaryIncrementDTO> incrementDTOs = increments.stream().map(this::mapToDTO).collect(Collectors.toList());
        SalaryIncrementDTO latestHike = incrementDTOs.isEmpty() ? null : incrementDTOs.get(0);

        // Payslips
        List<PayrollResponseDTO> payslips = payrollService.getMyPayslips(employee);

        // Letters
        List<OfficialLetterDTO> letters = letterService.getMyLetters(email);

        return MyFinanceSummaryDTO.builder()
                .employeeId(employee.getId())
                .employeeName((employee.getFirstName() != null ? employee.getFirstName() : "") + " " +
                        (employee.getLastName() != null ? employee.getLastName() : "").trim())
                .employeeCode(employee.getEmployeeCode() != null ? employee.getEmployeeCode() : "EMP-" + employee.getId())
                .department(employee.getDepartment() != null ? employee.getDepartment() : "General")
                .designation(employee.getDesignation() != null ? employee.getDesignation() : "Associate")
                .monthlyGrossSalary(grossMonthly)
                .monthlyNetTakeHome(netMonthly)
                .annualCtc(annualCtc)
                .annualTakeHome(annualTakeHome)
                .earnings(EarningsBreakdownDTO.builder()
                        .basic(basic)
                        .hra(hra)
                        .special(special)
                        .conveyance(conveyance)
                        .gross(grossMonthly)
                        .build())
                .deductions(DeductionsBreakdownDTO.builder()
                        .pf(pf)
                        .professionalTax(pt)
                        .taxDeduction(tax)
                        .totalDeductions(totalDeductions)
                        .build())
                .taxProjection(AnnualTaxProjectionDTO.builder()
                        .annualGross(annualCtc)
                        .standardDeduction(stdDeduction)
                        .section80cPf(annualPf)
                        .taxableIncome(taxableIncome)
                        .projectedAnnualTax(projectedAnnualTax)
                        .projectedAnnualTakeHome(annualTakeHome)
                        .build())
                .latestHike(latestHike)
                .allIncrements(incrementDTOs)
                .recentPayslips(payslips)
                .officialLetters(letters)
                .build();
    }

    @Transactional(readOnly = true)
    public List<SalaryIncrementDTO> getEmployeeIncrements(Long employeeId) {
        return salaryIncrementRepository.findByEmployeeIdOrderByEffectiveDateDesc(employeeId)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SalaryIncrementDTO> getMyIncrements(String email) {
        User employee = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return getEmployeeIncrements(employee.getId());
    }

    private SalaryIncrementDTO mapToDTO(SalaryIncrement inc) {
        User emp = inc.getEmployee();
        String name = emp != null ? ((emp.getFirstName() != null ? emp.getFirstName() : "") + " " +
                (emp.getLastName() != null ? emp.getLastName() : "")).trim() : "Unknown";
        String adminName = inc.getApprovedBy() != null ?
                (inc.getApprovedBy().getFirstName() + " " + inc.getApprovedBy().getLastName()).trim() : "HR Department";

        return SalaryIncrementDTO.builder()
                .id(inc.getId())
                .employeeId(emp != null ? emp.getId() : null)
                .employeeName(name)
                .employeeCode(emp != null ? emp.getEmployeeCode() : null)
                .previousSalary(inc.getPreviousSalary())
                .revisedSalary(inc.getRevisedSalary())
                .hikeAmount(inc.getHikeAmount())
                .hikePercentage(inc.getHikePercentage())
                .effectiveDate(inc.getEffectiveDate())
                .effectiveMonth(inc.getEffectiveMonth())
                .effectiveYear(inc.getEffectiveYear())
                .reason(inc.getReason())
                .revisedDesignation(inc.getRevisedDesignation())
                .letterReference(inc.getLetterReference())
                .approvedByName(adminName)
                .createdAt(inc.getCreatedAt())
                .build();
    }
}
