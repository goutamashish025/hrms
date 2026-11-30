package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.IncomeTaxDeclaration;
import org.example.hrms.model.User;
import org.example.hrms.repository.IncomeTaxDeclarationRepository;
import org.example.hrms.repository.UserRepository;
import org.example.hrms.service.TaxCalculationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tax")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class TaxDeclarationController {

    private final IncomeTaxDeclarationRepository declarationRepository;
    private final UserRepository userRepository;
    private final TaxCalculationService taxCalculationService;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private double getAnnualSalary(User u) {
        double monthly = u.getSalary() != null ? u.getSalary() : 75000.0;
        return monthly * 12.0;
    }

    @GetMapping("/declaration")
    public ResponseEntity<ApiResponse<IncomeTaxDeclaration>> getDeclaration(
            @RequestParam(defaultValue = "2026-2027") String financialYear) {
        User user = getLoggedInUser();
        double annualSalary = getAnnualSalary(user);

        IncomeTaxDeclaration dec = declarationRepository.findByEmployeeAndFinancialYear(user, financialYear)
                .orElseGet(() -> IncomeTaxDeclaration.builder()
                        .employee(user)
                        .financialYear(financialYear)
                        .selectedRegime("NEW")
                        .grossAnnualSalary(annualSalary)
                        .section80c(150000.0)
                        .section80d(25000.0)
                        .hraAnnualRentPaid(180000.0)
                        .homeLoanInterest24b(0.0)
                        .nps80ccd1b(50000.0)
                        .submissionStatus("DRAFT")
                        .build());

        // Always recompute fresh metrics
        taxCalculationService.calculateTaxes(dec, annualSalary);
        return ResponseEntity.ok(new ApiResponse<>("success", "Tax declaration loaded", dec));
    }

    @PostMapping("/declaration")
    @Transactional
    public ResponseEntity<ApiResponse<IncomeTaxDeclaration>> saveDeclaration(
            @RequestBody IncomeTaxDeclaration request) {
        User user = getLoggedInUser();
        double annualSalary = getAnnualSalary(user);

        String fy = request.getFinancialYear() != null ? request.getFinancialYear() : "2026-2027";
        IncomeTaxDeclaration dec = declarationRepository.findByEmployeeAndFinancialYear(user, fy)
                .orElseGet(() -> IncomeTaxDeclaration.builder()
                        .employee(user)
                        .financialYear(fy)
                        .build());

        dec.setSelectedRegime(request.getSelectedRegime() != null ? request.getSelectedRegime() : "NEW");
        dec.setSection80c(request.getSection80c() != null ? request.getSection80c() : 0.0);
        dec.setSection80d(request.getSection80d() != null ? request.getSection80d() : 0.0);
        dec.setHraAnnualRentPaid(request.getHraAnnualRentPaid() != null ? request.getHraAnnualRentPaid() : 0.0);
        dec.setLandlordPan(request.getLandlordPan());
        dec.setHomeLoanInterest24b(request.getHomeLoanInterest24b() != null ? request.getHomeLoanInterest24b() : 0.0);
        dec.setNps80ccd1b(request.getNps80ccd1b() != null ? request.getNps80ccd1b() : 0.0);
        dec.setSubmissionStatus(request.getSubmissionStatus() != null ? request.getSubmissionStatus() : "SUBMITTED");

        taxCalculationService.calculateTaxes(dec, annualSalary);
        IncomeTaxDeclaration saved = declarationRepository.save(dec);

        return ResponseEntity.ok(new ApiResponse<>("success", "Income tax declaration saved & regime recomputed", saved));
    }
}
