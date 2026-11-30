package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.PayrollDTOs;
import org.example.hrms.enums.Role;
import org.example.hrms.exception.ForbiddenOperationException;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.PayrollRecord;
import org.example.hrms.model.PayrollStatus;
import org.example.hrms.model.User;
import org.example.hrms.repository.PayrollRecordRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayrollRecordRepository payrollRecordRepository;
    private final UserRepository userRepository;

    @Transactional
    public PayrollDTOs.PayrollSummaryDTO processMonthlyPayroll(int month, int year, String notes) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate paymentDate = ym.atEndOfMonth();

        List<User> activeEmployees = userRepository.findAll().stream()
                .filter(u -> u.getActive() != null && u.getActive() && u.getSalary() != null && u.getSalary() > 0)
                .collect(Collectors.toList());

        List<PayrollRecord> recordsToSave = new ArrayList<>();

        for (User emp : activeEmployees) {
            double gross = emp.getSalary();

            // Earnings breakdown
            double basic = round(gross * 0.50);
            double hra = round(gross * 0.20);
            double special = round(gross * 0.20);
            double conveyance = round(gross - (basic + hra + special));

            // Deductions
            double pf = round(basic * 0.12); // 12% PF
            double pt = 200.0; // Standard Professional Tax
            int lopDays = 0;
            double lopAmount = 0.0;

            double totalDeductions = round(pf + pt + lopAmount);
            double netSalary = round(gross - totalDeductions);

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
            record.setLossOfPayDays(lopDays);
            record.setLossOfPayAmount(lopAmount);
            record.setTotalDeductions(totalDeductions);
            record.setNetSalary(netSalary);
            record.setStatus(record.getStatus() == PayrollStatus.PAID ? PayrollStatus.PAID : PayrollStatus.PROCESSED);
            record.setPaymentDate(paymentDate);
            record.setProcessedAt(LocalDateTime.now());
            record.setNotes(notes != null ? notes : "Regular monthly payroll cycle");

            recordsToSave.add(record);
        }

        payrollRecordRepository.saveAll(recordsToSave);
        return getMonthlySummary(month, year);
    }

    @Transactional(readOnly = true)
    public PayrollDTOs.PayrollSummaryDTO getMonthlySummary(int month, int year) {
        YearMonth ym = YearMonth.of(year, month);
        String monthLabel = ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));

        List<PayrollRecord> records = payrollRecordRepository.findByMonthAndYearOrderByGrossSalaryDesc(month, year);

        long count = records.size();
        double totalGross = 0.0;
        double totalDeductions = 0.0;
        double totalNet = 0.0;
        boolean allPaid = count > 0;

        List<PayrollDTOs.PayrollResponseDTO> responseDTOs = new ArrayList<>();
        for (PayrollRecord r : records) {
            totalGross += (r.getGrossSalary() != null ? r.getGrossSalary() : 0.0);
            totalDeductions += (r.getTotalDeductions() != null ? r.getTotalDeductions() : 0.0);
            totalNet += (r.getNetSalary() != null ? r.getNetSalary() : 0.0);
            if (r.getStatus() != PayrollStatus.PAID) {
                allPaid = false;
            }
            responseDTOs.add(mapToDTO(r));
        }

        return PayrollDTOs.PayrollSummaryDTO.builder()
                .month(month)
                .year(year)
                .monthLabel(monthLabel)
                .totalEmployees(count)
                .totalGrossSalary(round(totalGross))
                .totalDeductions(round(totalDeductions))
                .totalNetDisbursed(round(totalNet))
                .isProcessed(count > 0)
                .isAllPaid(allPaid)
                .records(responseDTOs)
                .build();
    }

    @Transactional
    public PayrollDTOs.PayrollSummaryDTO markMonthAsPaid(int month, int year) {
        List<PayrollRecord> records = payrollRecordRepository.findByMonthAndYearOrderByGrossSalaryDesc(month, year);
        if (records.isEmpty()) {
            throw new ResourceNotFoundException("No payroll records found for " + month + "/" + year + " to mark as paid.");
        }

        LocalDate today = LocalDate.now();
        for (PayrollRecord r : records) {
            r.setStatus(PayrollStatus.PAID);
            r.setPaymentDate(today);
        }

        payrollRecordRepository.saveAll(records);
        return getMonthlySummary(month, year);
    }

    @Transactional(readOnly = true)
    public List<PayrollDTOs.PayrollResponseDTO> getMyPayslips(User employee) {
        List<PayrollRecord> records = payrollRecordRepository.findByEmployeeOrderByYearDescMonthDesc(employee);
        return records.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PayrollDTOs.PayrollResponseDTO getPayslipById(Long id, User currentUser) {
        PayrollRecord record = payrollRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll record not found with id: " + id));

        boolean isHrOrAdmin = currentUser.getRole() == Role.HR_MANAGER || currentUser.getRole() == Role.ADMIN;
        boolean isOwner = currentUser.getId().equals(record.getEmployee().getId());

        if (!isHrOrAdmin && !isOwner) {
            throw new ForbiddenOperationException("Access denied: You can only view your own payslips.");
        }

        return mapToDTO(record);
    }

    private PayrollDTOs.PayrollResponseDTO mapToDTO(PayrollRecord r) {
        User emp = r.getEmployee();
        String name = emp != null ? ((emp.getFirstName() != null ? emp.getFirstName() : "") + " " +
                (emp.getLastName() != null ? emp.getLastName() : "")).trim() : "Unknown";

        YearMonth ym = YearMonth.of(r.getYear(), r.getMonth());
        String monthLabel = ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));

        return PayrollDTOs.PayrollResponseDTO.builder()
                .id(r.getId())
                .employeeId(emp != null ? emp.getId() : null)
                .employeeCode(emp != null ? emp.getEmployeeCode() : null)
                .employeeName(name)
                .email(emp != null ? emp.getEmail() : null)
                .designation(emp != null ? emp.getDesignation() : null)
                .department(emp != null ? emp.getDepartment() : null)
                .month(r.getMonth())
                .year(r.getYear())
                .monthLabel(monthLabel)
                .paymentDate(r.getPaymentDate())
                .basicPay(r.getBasicPay())
                .hra(r.getHra())
                .specialAllowance(r.getSpecialAllowance())
                .conveyanceAllowance(r.getConveyanceAllowance())
                .grossSalary(r.getGrossSalary())
                .pfDeduction(r.getPfDeduction())
                .professionalTax(r.getProfessionalTax())
                .lossOfPayDays(r.getLossOfPayDays())
                .lossOfPayAmount(r.getLossOfPayAmount())
                .totalDeductions(r.getTotalDeductions())
                .netSalary(r.getNetSalary())
                .status(r.getStatus())
                .notes(r.getNotes())
                .build();
    }

    private double round(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
