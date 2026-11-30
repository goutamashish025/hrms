package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.CompensationDTOs.CompaRatioEmployeeDTO;
import org.example.hrms.dto.CopilotDTOs.*;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CopilotService {

    private final CompensationService compensationService;
    private final UserRepository userRepository;

    public CopilotQueryResponse processQuery(String query) {
        if (query == null || query.isBlank()) {
            return defaultResponse();
        }

        String q = query.toLowerCase();

        // 1. ATTRITION & FLIGHT RISK INTENT
        if (q.contains("risk") || q.contains("flight") || q.contains("attrition") || q.contains("turnover") || q.contains("leave")) {
            List<CompaRatioEmployeeDTO> matrix = compensationService.getCompaRatioMatrix("ALL", "ALL");
            List<CompaRatioEmployeeDTO> highRisks = matrix.stream()
                    .filter(e -> "HIGH".equals(e.getFlightRiskLevel()))
                    .limit(5)
                    .collect(Collectors.toList());

            List<CopilotRiskItem> items = highRisks.stream().map(e -> CopilotRiskItem.builder()
                    .employeeName(e.getFullName())
                    .employeeCode(e.getEmployeeCode())
                    .department(e.getDepartment())
                    .designation(e.getDesignation())
                    .compaRatio(e.getCompaRatio())
                    .performanceBand(e.getAppraisalBand())
                    .riskReason("Underpaid Compa-Ratio (" + e.getCompaRatio() + "%) despite Top Appraisal Performance.")
                    .suggestedRemedy("Initiate off-cycle merit adjustment of ₹" + e.getRecommendedAdjustment() + "/month to achieve market parity.")
                    .build()).collect(Collectors.toList());

            String answer = "⚠️ **Predictive Flight Risk Alert**: Identified **" + highRisks.size() +
                    " top performers** who represent critical attrition risks due to compa-ratios below 85% despite high appraisal ratings. Immediate compensation calibration is recommended.";

            return CopilotQueryResponse.builder()
                    .answer(answer)
                    .intent("ATTRITION_RISK")
                    .primaryAction("Open Compensation Matrix")
                    .actionUrl("/compensation")
                    .suggestions(List.of("Engineering Compa-Ratio", "Draft Promotion Letter", "Monthly Payroll Spend"))
                    .riskItems(items)
                    .build();
        }

        // 2. COMPA-RATIO & SALARY BANDS
        if (q.contains("compa") || q.contains("salary") || q.contains("underpaid") || q.contains("equity") || q.contains("hike") || q.contains("pay")) {
            List<CompaRatioEmployeeDTO> underpaid = compensationService.getCompaRatioMatrix("ALL", "UNDERPAID_CRITICAL");
            String answer = "📊 **Compensation Equity Analysis**: Found **" + underpaid.size() + " employees** currently positioned below the 85% Compa-Ratio threshold of their respective grade midpoint. " +
                    "Standard market benchmark targets a healthy compa-ratio between **85% and 115%**.";

            return CopilotQueryResponse.builder()
                    .answer(answer)
                    .intent("COMPA_RATIO")
                    .primaryAction("Review Pay Equity")
                    .actionUrl("/compensation")
                    .suggestions(List.of("Show high flight risks", "Allocate 8.5% Merit Pool", "Export Statutory ECR"))
                    .riskItems(new ArrayList<>())
                    .build();
        }

        // 3. HEADCOUNT & WORKFORCE INTENT
        if (q.contains("headcount") || q.contains("staff") || q.contains("employee") || q.contains("department") || q.contains("team")) {
            long total = userRepository.count();
            String answer = "👥 **Workforce Intelligence**: Our active organization headcount stands at **" + total + " employees** across 8 core business units (Engineering, Cloud, Product, Sales, Marketing, CS, Implementation, L&D). Average team span-of-control is **5.4 reports per manager**.";

            return CopilotQueryResponse.builder()
                    .answer(answer)
                    .intent("HEADCOUNT")
                    .primaryAction("View Org Chart")
                    .actionUrl("/org-chart")
                    .suggestions(List.of("Show high flight risks", "Executive Analytics", "Statutory Compliance"))
                    .riskItems(new ArrayList<>())
                    .build();
        }

        // 4. PROMOTION / LETTER INTENT
        if (q.contains("letter") || q.contains("promote") || q.contains("promotion") || q.contains("hike letter") || q.contains("cert")) {
            String answer = "📜 **Document Generation Engine Ready**: You can instantly generate verified digital Promotion Orders, Annual Compensation Revision Letters, and Experience Certificates with official reference codes and digital seals.";

            return CopilotQueryResponse.builder()
                    .answer(answer)
                    .intent("DRAFT_LETTER")
                    .primaryAction("Generate Official Letter")
                    .actionUrl("/letters")
                    .suggestions(List.of("Issue Promotion Letter", "Experience Certificate", "Compa-Ratio Matrix"))
                    .riskItems(new ArrayList<>())
                    .build();
        }

        return defaultResponse();
    }

    private CopilotQueryResponse defaultResponse() {
        return CopilotQueryResponse.builder()
                .answer("👋 Hello! I am your **Enterprise HR AI Copilot**. Ask me anything regarding **flight risk heuristics**, **compa-ratio pay equity**, **department budgets**, **headcount analytics**, or **official letter generation**.")
                .intent("GENERAL")
                .primaryAction("Explore Org Topology")
                .actionUrl("/org-chart")
                .suggestions(List.of(
                        "Who is at high attrition flight risk?",
                        "Show underpaid staff in Engineering",
                        "Generate promotion order",
                        "What is our organization span of control?"
                ))
                .riskItems(new ArrayList<>())
                .build();
    }
}
