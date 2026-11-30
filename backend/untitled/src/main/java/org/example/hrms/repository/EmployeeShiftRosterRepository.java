package org.example.hrms.repository;

import org.example.hrms.model.EmployeeShiftRoster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeShiftRosterRepository extends JpaRepository<EmployeeShiftRoster, Long> {

    List<EmployeeShiftRoster> findByEmployeeIdAndAssignedDateBetween(Long employeeId, LocalDate startDate, LocalDate endDate);

    List<EmployeeShiftRoster> findByAssignedDateBetween(LocalDate startDate, LocalDate endDate);

    Optional<EmployeeShiftRoster> findByEmployeeIdAndAssignedDate(Long employeeId, LocalDate assignedDate);

    @Query("SELECT r FROM EmployeeShiftRoster r JOIN FETCH r.employee e JOIN FETCH r.shift s " +
           "WHERE r.assignedDate BETWEEN :startDate AND :endDate " +
           "AND (:department IS NULL OR LOWER(e.department) = LOWER(:department)) " +
           "ORDER BY e.firstName ASC, e.lastName ASC, r.assignedDate ASC")
    List<EmployeeShiftRoster> findRosterByDateRangeAndDepartment(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("department") String department
    );

    boolean existsByEmployeeIdAndAssignedDate(Long employeeId, LocalDate assignedDate);
}
