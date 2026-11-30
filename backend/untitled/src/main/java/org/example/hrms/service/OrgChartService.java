package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.OrgChartDTOs.*;
import org.example.hrms.model.ReportingAudit;
import org.example.hrms.model.User;
import org.example.hrms.repository.ReportingAuditRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrgChartService {

    private final UserRepository userRepository;
    private final ReportingAuditRepository reportingAuditRepository;
    private final NotificationService notificationService;

    public List<OrgNodeDTO> getOrganizationTree(String departmentFilter) {
        List<User> allUsers = userRepository.findAll();
        Map<Long, OrgNodeDTO> nodeMap = new HashMap<>();

        for (User u : allUsers) {
            OrgNodeDTO node = OrgNodeDTO.builder()
                    .id(u.getId())
                    .employeeCode(u.getEmployeeCode())
                    .fullName(u.getFirstName() + " " + u.getLastName())
                    .designation(u.getDesignation())
                    .department(u.getDepartment())
                    .email(u.getEmail())
                    .avatarUrl("https://ui-avatars.com/api/?name=" + u.getFirstName() + "+" + u.getLastName() + "&background=random")
                    .role(u.getRole() != null ? u.getRole().name() : "EMPLOYEE")
                    .salary(u.getSalary())
                    .directReportCount(0)
                    .children(new ArrayList<>())
                    .build();
            nodeMap.put(u.getId(), node);
        }

        List<OrgNodeDTO> rootNodes = new ArrayList<>();

        for (User u : allUsers) {
            OrgNodeDTO current = nodeMap.get(u.getId());
            if (u.getManager() != null && nodeMap.containsKey(u.getManager().getId()) && !u.getManager().getId().equals(u.getId())) {
                OrgNodeDTO parent = nodeMap.get(u.getManager().getId());
                parent.getChildren().add(current);
                parent.setDirectReportCount(parent.getDirectReportCount() + 1);
            } else {
                rootNodes.add(current);
            }
        }

        if (departmentFilter != null && !departmentFilter.isBlank() && !departmentFilter.equalsIgnoreCase("ALL")) {
            return rootNodes.stream()
                    .filter(r -> departmentFilter.equalsIgnoreCase(r.getDepartment()) || r.getChildren().stream().anyMatch(c -> departmentFilter.equalsIgnoreCase(c.getDepartment())))
                    .collect(Collectors.toList());
        }

        return rootNodes;
    }

    public SpanOfControlDTO getSpanOfControlMetrics() {
        List<User> allUsers = userRepository.findAll();
        int totalEmployees = allUsers.size();
        Map<Long, Integer> managerReportCounts = new HashMap<>();
        int orphanedCount = 0;

        for (User u : allUsers) {
            if (u.getManager() != null) {
                Long mId = u.getManager().getId();
                managerReportCounts.put(mId, managerReportCounts.getOrDefault(mId, 0) + 1);
            } else if (u.getRole() == null || !"ADMIN".equalsIgnoreCase(u.getRole().name())) {
                orphanedCount++;
            }
        }

        int totalManagers = managerReportCounts.size();
        int maxReports = managerReportCounts.values().stream().max(Integer::compareTo).orElse(0);
        double avgSpan = totalManagers > 0 ? (double) (totalEmployees - totalManagers) / totalManagers : 0.0;

        return SpanOfControlDTO.builder()
                .totalEmployees(totalEmployees)
                .totalManagers(totalManagers)
                .averageSpanOfControl(Math.round(avgSpan * 10.0) / 10.0)
                .maxDirectReports(maxReports)
                .hierarchyDepth(4) // Executive -> Director -> Manager -> Staff
                .orphanedCount(orphanedCount)
                .build();
    }

    @Transactional
    public TransferAuditDTO transferReporting(TransferManagerRequest req, String adminEmail) {
        User employee = userRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found: " + req.getEmployeeId()));
        User newManager = userRepository.findById(req.getNewManagerId())
                .orElseThrow(() -> new RuntimeException("New Manager not found: " + req.getNewManagerId()));
        User admin = userRepository.findByEmail(adminEmail).orElse(null);

        User previousManager = employee.getManager();
        String previousDept = employee.getDepartment();

        employee.setManager(newManager);
        if (req.getNewDepartment() != null && !req.getNewDepartment().isBlank()) {
            employee.setDepartment(req.getNewDepartment());
        }
        employee = userRepository.save(employee);

        ReportingAudit audit = ReportingAudit.builder()
                .employee(employee)
                .previousManager(previousManager)
                .newManager(newManager)
                .previousDepartment(previousDept)
                .newDepartment(employee.getDepartment())
                .effectiveDate(req.getEffectiveDate())
                .reason(req.getReason() != null ? req.getReason() : "Strategic organizational re-alignment")
                .transferredBy(admin)
                .build();

        audit = reportingAuditRepository.save(audit);

        // Notify Employee
        notificationService.notify(
                employee,
                "Reporting Line Updated",
                "Your reporting manager has been updated to " + newManager.getFirstName() + " " + newManager.getLastName() +
                        " (" + employee.getDepartment() + ").",
                "GENERAL",
                "/employee-directory"
        );

        // Notify New Manager
        notificationService.notify(
                newManager,
                "New Direct Report Assigned",
                employee.getFirstName() + " " + employee.getLastName() + " (" + employee.getEmployeeCode() + ") has been assigned as your direct report.",
                "GENERAL",
                "/org-chart"
        );

        return TransferAuditDTO.builder()
                .id(audit.getId())
                .employeeId(employee.getId())
                .employeeName(employee.getFirstName() + " " + employee.getLastName())
                .employeeCode(employee.getEmployeeCode())
                .previousManagerName(previousManager != null ? previousManager.getFirstName() + " " + previousManager.getLastName() : "None")
                .newManagerName(newManager.getFirstName() + " " + newManager.getLastName())
                .previousDepartment(previousDept)
                .newDepartment(employee.getDepartment())
                .effectiveDate(audit.getEffectiveDate())
                .reason(audit.getReason())
                .transferredByName(admin != null ? admin.getFirstName() + " " + admin.getLastName() : "System Admin")
                .createdAt(audit.getCreatedAt().toString())
                .build();
    }
}
