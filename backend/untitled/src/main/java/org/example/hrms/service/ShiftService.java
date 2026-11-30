package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.ShiftDTOs.*;
import org.example.hrms.model.EmployeeShiftRoster;
import org.example.hrms.model.Shift;
import org.example.hrms.model.User;
import org.example.hrms.repository.EmployeeShiftRosterRepository;
import org.example.hrms.repository.ShiftRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final EmployeeShiftRosterRepository rosterRepository;
    private final UserRepository userRepository;

    @PostConstruct
    public void initDefaultShiftsAndSeedRoster() {
        if (shiftRepository.count() == 0) {
            log.info("Initializing enterprise default shifts...");
            List<Shift> defaults = List.of(
                    Shift.builder()
                            .name("General Shift")
                            .shiftCode("GEN")
                            .startTime(LocalTime.of(9, 0))
                            .endTime(LocalTime.of(18, 0))
                            .graceTimeMinutes(15)
                            .nightShift(false)
                            .color("#2563eb")
                            .description("Standard business hours (09:00 AM - 06:00 PM)")
                            .build(),
                    Shift.builder()
                            .name("Morning Shift")
                            .shiftCode("MORN")
                            .startTime(LocalTime.of(6, 0))
                            .endTime(LocalTime.of(15, 0))
                            .graceTimeMinutes(15)
                            .nightShift(false)
                            .color("#059669")
                            .description("Early operational & customer support (06:00 AM - 03:00 PM)")
                            .build(),
                    Shift.builder()
                            .name("Afternoon Shift")
                            .shiftCode("AFTN")
                            .startTime(LocalTime.of(14, 0))
                            .endTime(LocalTime.of(23, 0))
                            .graceTimeMinutes(15)
                            .nightShift(false)
                            .color("#d97706")
                            .description("Mid-day & evening coverage (02:00 PM - 11:00 PM)")
                            .build(),
                    Shift.builder()
                            .name("Night Shift")
                            .shiftCode("NGHT")
                            .startTime(LocalTime.of(22, 0))
                            .endTime(LocalTime.of(7, 0))
                            .graceTimeMinutes(15)
                            .nightShift(true)
                            .color("#7c3aed")
                            .description("Overnight infra monitoring & 24/7 ops (10:00 PM - 07:00 AM)")
                            .build(),
                    Shift.builder()
                            .name("Rotational Support")
                            .shiftCode("ROT")
                            .startTime(LocalTime.of(10, 0))
                            .endTime(LocalTime.of(19, 0))
                            .graceTimeMinutes(15)
                            .nightShift(false)
                            .color("#0891b2")
                            .description("Flexible customer success rotation (10:00 AM - 07:00 PM)")
                            .build()
            );
            shiftRepository.saveAll(defaults);
            log.info("Saved 5 standard enterprise shifts.");
        }

        // Seed initial shift rosters for the current week if roster table is empty
        if (rosterRepository.count() == 0) {
            seedInitialRoster();
        }
    }

    private void seedInitialRoster() {
        try {
            List<User> employees = userRepository.findAll();
            if (employees.isEmpty()) return;

            List<Shift> shifts = shiftRepository.findAll();
            if (shifts.isEmpty()) return;

            Map<String, Shift> shiftMap = shifts.stream()
                    .collect(Collectors.toMap(Shift::getShiftCode, s -> s));

            Shift genShift = shiftMap.getOrDefault("GEN", shifts.get(0));
            Shift mornShift = shiftMap.getOrDefault("MORN", genShift);
            Shift aftnShift = shiftMap.getOrDefault("AFTN", genShift);
            Shift nghtShift = shiftMap.getOrDefault("NGHT", genShift);

            LocalDate today = LocalDate.now();
            LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1); // Monday
            List<EmployeeShiftRoster> initialRosters = new ArrayList<>();

            for (User emp : employees) {
                // Determine department-based shift distribution
                Shift assignedShift = genShift;
                String dept = emp.getDepartment() != null ? emp.getDepartment().toLowerCase() : "";

                if (dept.contains("cloud") || dept.contains("infrastructure")) {
                    assignedShift = (emp.getId() % 2 == 0) ? nghtShift : mornShift;
                } else if (dept.contains("customer") || dept.contains("support")) {
                    assignedShift = (emp.getId() % 2 == 0) ? aftnShift : mornShift;
                } else if (dept.contains("sales")) {
                    assignedShift = (emp.getId() % 3 == 0) ? aftnShift : genShift;
                }

                // Assign Monday through Friday (or full 7 days)
                for (int i = 0; i < 7; i++) {
                    LocalDate date = startOfWeek.plusDays(i);
                    initialRosters.add(EmployeeShiftRoster.builder()
                            .employee(emp)
                            .shift(assignedShift)
                            .assignedDate(date)
                            .assignedAt(LocalDateTime.now())
                            .notes("Auto-assigned standard roster")
                            .build());
                }
            }

            rosterRepository.saveAll(initialRosters);
            log.info("Successfully seeded {} shift roster entries for {} employees.", initialRosters.size(), employees.size());
        } catch (Exception e) {
            log.warn("Failed to seed initial rosters: {}", e.getMessage());
        }
    }

    public List<Shift> getAllShifts() {
        return shiftRepository.findAll();
    }

    public Shift createOrUpdateShift(Shift shift) {
        return shiftRepository.save(shift);
    }

    @Transactional
    public RosterEntryDTO assignShift(AssignShiftRequest req, String managerEmail) {
        User employee = userRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + req.getEmployeeId()));
        Shift shift = shiftRepository.findById(req.getShiftId())
                .orElseThrow(() -> new RuntimeException("Shift not found with id: " + req.getShiftId()));

        User manager = null;
        if (managerEmail != null) {
            manager = userRepository.findByEmail(managerEmail).orElse(null);
        }

        EmployeeShiftRoster roster = rosterRepository
                .findByEmployeeIdAndAssignedDate(employee.getId(), req.getAssignedDate())
                .orElse(EmployeeShiftRoster.builder()
                        .employee(employee)
                        .assignedDate(req.getAssignedDate())
                        .build());

        roster.setShift(shift);
        roster.setAssignedBy(manager);
        roster.setAssignedAt(LocalDateTime.now());
        roster.setNotes(req.getNotes());

        EmployeeShiftRoster saved = rosterRepository.save(roster);
        return mapToDTO(saved);
    }

    @Transactional
    public Map<String, Object> bulkAssignShifts(BulkShiftAssignRequest req, String managerEmail) {
        Shift shift = shiftRepository.findById(req.getShiftId())
                .orElseThrow(() -> new RuntimeException("Shift not found with id: " + req.getShiftId()));

        User manager = managerEmail != null ? userRepository.findByEmail(managerEmail).orElse(null) : null;

        List<User> targetEmployees;
        if (req.getEmployeeIds() != null && !req.getEmployeeIds().isEmpty()) {
            targetEmployees = userRepository.findAllById(req.getEmployeeIds());
        } else if (req.getDepartment() != null && !req.getDepartment().trim().isEmpty() && !req.getDepartment().equalsIgnoreCase("ALL")) {
            targetEmployees = userRepository.findByDepartmentIgnoreCase(req.getDepartment().trim());
        } else {
            targetEmployees = userRepository.findAll();
        }

        if (targetEmployees.isEmpty()) {
            return Map.of("message", "No matching employees found for assignment", "count", 0);
        }

        List<EmployeeShiftRoster> toSave = new ArrayList<>();
        LocalDate cur = req.getStartDate();
        LocalDate end = req.getEndDate();

        for (User emp : targetEmployees) {
            LocalDate date = cur;
            while (!date.isAfter(end)) {
                EmployeeShiftRoster roster = rosterRepository
                        .findByEmployeeIdAndAssignedDate(emp.getId(), date)
                        .orElse(EmployeeShiftRoster.builder()
                                .employee(emp)
                                .assignedDate(date)
                                .build());

                roster.setShift(shift);
                roster.setAssignedBy(manager);
                roster.setAssignedAt(LocalDateTime.now());
                roster.setNotes(req.getNotes());
                toSave.add(roster);

                date = date.plusDays(1);
            }
        }

        rosterRepository.saveAll(toSave);
        return Map.of(
                "message", "Successfully assigned " + shift.getName() + " to " + targetEmployees.size() + " employees.",
                "totalAssignments", toSave.size(),
                "employeesCount", targetEmployees.size()
        );
    }

    public List<RosterEntryDTO> getMyRoster(String employeeEmail, LocalDate startDate, LocalDate endDate) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + employeeEmail));

        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(7);
        LocalDate end = endDate != null ? endDate : LocalDate.now().plusDays(21);

        return rosterRepository.findByEmployeeIdAndAssignedDateBetween(employee.getId(), start, end)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RosterEntryDTO> getRosterCalendar(LocalDate startDate, LocalDate endDate, String department) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
        LocalDate end = endDate != null ? endDate : start.plusDays(6);

        String deptFilter = (department == null || department.trim().isEmpty() || department.equalsIgnoreCase("ALL")) ? null : department.trim();

        return rosterRepository.findRosterByDateRangeAndDepartment(start, end, deptFilter)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteAssignment(Long id) {
        rosterRepository.deleteById(id);
    }

    private RosterEntryDTO mapToDTO(EmployeeShiftRoster r) {
        String empName = (r.getEmployee().getFirstName() + " " + r.getEmployee().getLastName()).trim();
        return RosterEntryDTO.builder()
                .id(r.getId())
                .employeeId(r.getEmployee().getId())
                .employeeCode(r.getEmployee().getEmployeeCode())
                .employeeName(empName)
                .department(r.getEmployee().getDepartment())
                .shiftId(r.getShift().getId())
                .shiftName(r.getShift().getName())
                .shiftCode(r.getShift().getShiftCode())
                .startTime(r.getShift().getStartTime())
                .endTime(r.getShift().getEndTime())
                .color(r.getShift().getColor())
                .nightShift(r.getShift().isNightShift())
                .assignedDate(r.getAssignedDate())
                .notes(r.getNotes())
                .build();
    }
}
