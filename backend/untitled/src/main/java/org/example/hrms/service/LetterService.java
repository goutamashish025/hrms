package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.LetterDTOs.*;
import org.example.hrms.model.OfficialLetter;
import org.example.hrms.model.SalaryIncrement;
import org.example.hrms.model.User;
import org.example.hrms.repository.OfficialLetterRepository;
import org.example.hrms.repository.SalaryIncrementRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LetterService {

    private final OfficialLetterRepository letterRepository;
    private final UserRepository userRepository;
    private final SalaryIncrementRepository salaryIncrementRepository;
    private final NotificationService notificationService;

    @Transactional
    public OfficialLetterDTO generateOfficialLetter(GenerateLetterRequest req, String adminEmail) {
        User employee = userRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found: " + req.getEmployeeId()));
        User admin = userRepository.findByEmail(adminEmail).orElse(null);

        String refNum = "HR/2026/" + req.getLetterType().substring(0, 4).toUpperCase() + "-" + (100 + (int)(Math.random() * 900));
        String hash = UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        String subject = "Official Letter: " + req.getLetterType().replace("_", " ");
        if ("PROMOTION".equalsIgnoreCase(req.getLetterType())) {
            subject = "Promotion Order & Elevation to " + (req.getRevisedDesignation() != null ? req.getRevisedDesignation() : "Senior Role");
        } else if ("COMPENSATION_HIKE".equalsIgnoreCase(req.getLetterType())) {
            subject = "Annual Merit Compensation Revision 2026";
        } else if ("TRANSFER".equalsIgnoreCase(req.getLetterType())) {
            subject = "Internal Department Transfer Order";
        }

        String bodyHtml = buildLetterTemplate(employee, req, refNum, hash);

        OfficialLetter letter = OfficialLetter.builder()
                .employee(employee)
                .referenceNumber(refNum)
                .letterType(req.getLetterType())
                .subject(subject)
                .bodyHtml(bodyHtml)
                .revisedDesignation(req.getRevisedDesignation())
                .revisedSalary(req.getRevisedSalary())
                .verificationHash(hash)
                .issuedBy(admin)
                .build();

        letter = letterRepository.save(letter);

        // Update employee record if promotion, compensation hike, or transfer
        if ("PROMOTION".equalsIgnoreCase(req.getLetterType()) || "COMPENSATION_HIKE".equalsIgnoreCase(req.getLetterType())) {
            Double oldSalary = employee.getSalary() != null ? employee.getSalary() : 50000.0;
            if (req.getRevisedDesignation() != null && !req.getRevisedDesignation().isBlank()) {
                employee.setDesignation(req.getRevisedDesignation());
            }
            if (req.getRevisedSalary() != null && req.getRevisedSalary() > 0) {
                employee.setSalary(req.getRevisedSalary());

                // Record salary hike
                LocalDate effDate = req.getEffectiveDate() != null ? req.getEffectiveDate() : LocalDate.now();

                SalaryIncrement increment = SalaryIncrement.builder()
                        .employee(employee)
                        .previousSalary(oldSalary)
                        .revisedSalary(req.getRevisedSalary())
                        .effectiveDate(effDate)
                        .effectiveMonth(effDate.getMonthValue())
                        .effectiveYear(effDate.getYear())
                        .reason(req.getLetterType() + (req.getNotes() != null ? ": " + req.getNotes() : ""))
                        .revisedDesignation(req.getRevisedDesignation())
                        .letterReference(refNum)
                        .approvedBy(admin)
                        .build();
                salaryIncrementRepository.save(increment);
            }
            userRepository.save(employee);
        } else if ("TRANSFER".equalsIgnoreCase(req.getLetterType()) && req.getNewDepartment() != null) {
            employee.setDepartment(req.getNewDepartment());
            userRepository.save(employee);
        }

        // Notify Employee
        notificationService.notify(
                employee,
                "Official Document Issued",
                "An official " + req.getLetterType().replace("_", " ") + " has been issued to your personnel vault. Ref: " + refNum,
                "GENERAL",
                "/letters"
        );

        return mapToDTO(letter);
    }

    public List<OfficialLetterDTO> getEmployeeLetters(Long employeeId) {
        return letterRepository.findByEmployeeIdOrderByIssuedAtDesc(employeeId)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<OfficialLetterDTO> getMyLetters(String email) {
        User employee = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        return getEmployeeLetters(employee.getId());
    }

    public List<OfficialLetterDTO> getAllLetters() {
        return letterRepository.findAllByOrderByIssuedAtDesc()
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public OfficialLetterDTO getLetterById(Long id) {
        OfficialLetter letter = letterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Letter not found: " + id));
        return mapToDTO(letter);
    }

    private String buildLetterTemplate(User emp, GenerateLetterRequest req, String refNum, String hash) {
        LocalDate date = req.getEffectiveDate() != null ? req.getEffectiveDate() : LocalDate.now();
        return "<div class='official-letter-body'>" +
                "<p><strong>Date:</strong> " + date + "<br><strong>Ref:</strong> " + refNum + "</p>" +
                "<p>To,<br><strong>" + emp.getFirstName() + " " + emp.getLastName() + "</strong><br>" +
                "Employee Code: " + emp.getEmployeeCode() + "<br>" +
                "Department: " + emp.getDepartment() + "</p>" +
                "<p><strong>Subject: " + req.getLetterType().replace("_", " ") + " Order</strong></p>" +
                "<p>Dear " + emp.getFirstName() + ",</p>" +
                "<p>The Management and Board of Directors are pleased to officially communicate this order regarding your role at the Organization.</p>" +
                (req.getRevisedDesignation() != null ? "<p>Effective <strong>" + date + "</strong>, your official corporate designation is elevated to <strong>" + req.getRevisedDesignation() + "</strong>.</p>" : "") +
                (req.getRevisedSalary() != null ? "<p>Your revised monthly gross compensation is established at <strong>₹" + String.format("%,.2f", req.getRevisedSalary()) + "</strong> per month.</p>" : "") +
                "<p>" + (req.getNotes() != null && !req.getNotes().isBlank() ? req.getNotes() : "We thank you for your commitment to excellence, customer dedication, and continued technical leadership.") + "</p>" +
                "<div style='margin-top: 40px; display: flex; justify-content: space-between;'>" +
                "<div><p>Authorized Signatory<br><strong>Chief People Officer (CPO)</strong><br>Corporate Human Resources</p></div>" +
                "<div style='text-align: right;'><p>Cryptographic Verification Token:<br><code>" + hash + "</code></p></div>" +
                "</div>" +
                "</div>";
    }

    @PostConstruct
    public void seedSampleLetters() {
        if (letterRepository.count() > 0) return;

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) return;

        User emp = users.get(0);
        OfficialLetter l1 = OfficialLetter.builder()
                .employee(emp)
                .referenceNumber("HR/2026/PROM-101")
                .letterType("PROMOTION")
                .subject("Promotion Order: Senior Principal Architect")
                .bodyHtml("<p>Congratulations on your elevation to Senior Principal Architect in recognition of technical excellence.</p>")
                .revisedDesignation("Senior Principal Architect")
                .revisedSalary(185000.0)
                .verificationHash("VERIF-89C32A")
                .build();

        letterRepository.save(l1);
        log.info("Seeded initial official corporate letters.");
    }

    private OfficialLetterDTO mapToDTO(OfficialLetter l) {
        return OfficialLetterDTO.builder()
                .id(l.getId())
                .employeeId(l.getEmployee() != null ? l.getEmployee().getId() : null)
                .employeeName(l.getEmployee() != null ? l.getEmployee().getFirstName() + " " + l.getEmployee().getLastName() : "Staff")
                .employeeCode(l.getEmployee() != null ? l.getEmployee().getEmployeeCode() : "")
                .department(l.getEmployee() != null ? l.getEmployee().getDepartment() : "")
                .referenceNumber(l.getReferenceNumber())
                .letterType(l.getLetterType())
                .subject(l.getSubject())
                .bodyHtml(l.getBodyHtml())
                .revisedDesignation(l.getRevisedDesignation())
                .revisedSalary(l.getRevisedSalary())
                .verificationHash(l.getVerificationHash())
                .issuedByName(l.getIssuedBy() != null ? l.getIssuedBy().getFirstName() + " " + l.getIssuedBy().getLastName() : "Executive Office")
                .issuedAt(l.getIssuedAt())
                .build();
    }
}
