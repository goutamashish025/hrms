package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.GeofenceDTOs.*;
import org.example.hrms.model.AttendancePunchRecord;
import org.example.hrms.model.OfficeBranch;
import org.example.hrms.model.User;
import org.example.hrms.repository.AttendancePunchRepository;
import org.example.hrms.repository.OfficeBranchRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeofenceAttendanceService {

    private final OfficeBranchRepository branchRepository;
    private final AttendancePunchRepository punchRepository;
    private final UserRepository userRepository;
    private final SecurityAuditService auditService;

    public List<OfficeBranchDTO> getAllBranches() {
        return branchRepository.findAllByOrderByIsHqDescCityAsc().stream()
                .map(this::mapToBranchDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PunchRecordDTO punchAttendance(GeofenceCheckInRequest req, String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeEmail));

        OfficeBranch branch = branchRepository.findById(req.getBranchId() != null ? req.getBranchId() : 1L)
                .orElseGet(() -> branchRepository.findAll().get(0));

        double userLat = req.getUserLatitude() != null ? req.getUserLatitude() : branch.getLatitude();
        double userLon = req.getUserLongitude() != null ? req.getUserLongitude() : branch.getLongitude();

        double distance = calculateDistanceMeters(userLat, userLon, branch.getLatitude(), branch.getLongitude());
        boolean withinGeofence = distance <= branch.getRadiusMeters();

        // Overtime simulation
        double workHours = "CHECK_OUT".equalsIgnoreCase(req.getPunchType()) ? 9.5 : 0.0;
        double otHours = workHours > 9.0 ? (workHours - 9.0) : 0.0;
        double compOff = otHours >= 3.0 ? 0.5 : 0.0;

        AttendancePunchRecord punch = AttendancePunchRecord.builder()
                .employee(employee)
                .branch(branch)
                .punchType(req.getPunchType() != null ? req.getPunchType() : "CHECK_IN")
                .latitude(userLat)
                .longitude(userLon)
                .distanceMeters(Math.round(distance * 10.0) / 10.0)
                .withinGeofence(withinGeofence)
                .selfieUrl(req.getSelfieData() != null ? req.getSelfieData() : "/uploads/selfies/punch_verified.jpg")
                .workHoursToday(workHours)
                .overtimeHours(otHours)
                .compOffEarned(compOff)
                .build();

        punch = punchRepository.save(punch);

        auditService.logAction(
                employeeEmail,
                employee.getRole() != null ? employee.getRole().name() : "EMPLOYEE",
                "GEOFENCE_PUNCH",
                "AttendancePunchRecord",
                punch.getId(),
                punch.getPunchType() + " at " + branch.getBranchName() + " (Distance: " + punch.getDistanceMeters() + "m, Geofence: " + withinGeofence + ")",
                "127.0.0.1"
        );

        return mapToPunchDTO(punch);
    }

    public List<PunchRecordDTO> getMyPunchHistory(String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeEmail));
        return punchRepository.findByEmployeeIdOrderByPunchTimeDesc(employee.getId())
                .stream().map(this::mapToPunchDTO).collect(Collectors.toList());
    }

    public List<PunchRecordDTO> getAllPunchHistory() {
        return punchRepository.findAllByOrderByPunchTimeDesc()
                .stream().map(this::mapToPunchDTO).collect(Collectors.toList());
    }

    // Haversine Great Circle distance in meters
    private double calculateDistanceMeters(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000; // Earth radius in meters
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    @PostConstruct
    public void seedBranches() {
        if (branchRepository.count() > 0) return;

        List<OfficeBranch> branches = List.of(
                OfficeBranch.builder().branchName("Bengaluru Corporate HQ (Whitefield)").city("Bengaluru").country("India").latitude(12.9716).longitude(77.5946).radiusMeters(300.0).currencyCode("INR").isHq(true).timezone("IST (UTC+5:30)").employeeCount(210).build(),
                OfficeBranch.builder().branchName("Mumbai Financial Hub (BKC)").city("Mumbai").country("India").latitude(19.0657).longitude(72.8687).radiusMeters(250.0).currencyCode("INR").isHq(false).timezone("IST (UTC+5:30)").employeeCount(75).build(),
                OfficeBranch.builder().branchName("US Delaware Subsidiary (Newark Innovation Center)").city("Newark").country("United States").latitude(39.6837).longitude(-75.7497).radiusMeters(400.0).currencyCode("USD").isHq(false).timezone("EST (UTC-5:00)").employeeCount(48).build(),
                OfficeBranch.builder().branchName("Singapore Regional Gateway (Marina Bay)").city("Singapore").country("Singapore").latitude(1.2838).longitude(103.8591).radiusMeters(250.0).currencyCode("USD").isHq(false).timezone("SGT (UTC+8:00)").employeeCount(28).build()
        );

        branchRepository.saveAll(branches);
        log.info("Seeded global multi-location office branches with GPS geofencing.");
    }

    private OfficeBranchDTO mapToBranchDTO(OfficeBranch b) {
        return OfficeBranchDTO.builder()
                .id(b.getId())
                .branchName(b.getBranchName())
                .city(b.getCity())
                .country(b.getCountry())
                .latitude(b.getLatitude())
                .longitude(b.getLongitude())
                .radiusMeters(b.getRadiusMeters())
                .currencyCode(b.getCurrencyCode())
                .isHq(b.isHq())
                .timezone(b.getTimezone())
                .employeeCount(b.getEmployeeCount())
                .build();
    }

    private PunchRecordDTO mapToPunchDTO(AttendancePunchRecord p) {
        return PunchRecordDTO.builder()
                .id(p.getId())
                .employeeId(p.getEmployee().getId())
                .employeeName(p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName())
                .employeeCode(p.getEmployee().getEmployeeCode())
                .branchName(p.getBranch() != null ? p.getBranch().getBranchName() : "HQ")
                .punchType(p.getPunchType())
                .latitude(p.getLatitude())
                .longitude(p.getLongitude())
                .distanceMeters(p.getDistanceMeters())
                .withinGeofence(p.isWithinGeofence())
                .workHoursToday(p.getWorkHoursToday())
                .overtimeHours(p.getOvertimeHours())
                .compOffEarned(p.getCompOffEarned())
                .punchTime(p.getPunchTime())
                .build();
    }
}
