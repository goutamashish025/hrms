package org.example.hrms.leave.repository;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.example.hrms.leave.entity.LeaveRequest;
import org.example.hrms.leave.enums.LeaveStatus;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    // Employee's own leaves
    List<LeaveRequest> findByEmployee(User employee);

    // All leaves by status (admin usage)
    List<LeaveRequest> findByStatus(LeaveStatus status);

    // Prevent overlapping leave
    boolean existsByEmployeeAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            User employee,
            LocalDate endDate,
            LocalDate startDate
    );

    // ✅ NEW — Manager can see only his team pending leaves
    List<LeaveRequest> findByEmployee_ManagerAndStatus(
            User manager,
            LeaveStatus status
    );

    List<LeaveRequest> findByEmployee_Manager(User manager);

    List<LeaveRequest> findByEmployeeIn(List<User> employees);

    List<LeaveRequest> findByEmployeeInAndStatus(List<User> employees, LeaveStatus status);

    @org.springframework.data.jpa.repository.Query("SELECT lr FROM LeaveRequest lr JOIN FETCH lr.employee e JOIN FETCH lr.leaveType lt WHERE lr.status = :status AND :date BETWEEN lr.startDate AND lr.endDate")
    List<LeaveRequest> findActiveLeavesOnDate(
            @org.springframework.data.repository.query.Param("status") LeaveStatus status,
            @org.springframework.data.repository.query.Param("date") LocalDate date
    );

    @org.springframework.data.jpa.repository.Query("SELECT lr FROM LeaveRequest lr JOIN FETCH lr.employee e JOIN FETCH lr.leaveType lt WHERE lr.employee IN :employees AND lr.status IN :statuses AND lr.startDate <= :endDate AND lr.endDate >= :startDate")
    List<LeaveRequest> findOverlappingLeavesForEmployees(
            @org.springframework.data.repository.query.Param("employees") List<User> employees,
            @org.springframework.data.repository.query.Param("statuses") List<LeaveStatus> statuses,
            @org.springframework.data.repository.query.Param("startDate") LocalDate startDate,
            @org.springframework.data.repository.query.Param("endDate") LocalDate endDate
    );

    @org.springframework.data.jpa.repository.Query("SELECT lr FROM LeaveRequest lr JOIN FETCH lr.employee e JOIN FETCH lr.leaveType lt LEFT JOIN e.manager m LEFT JOIN m.manager mm WHERE lr.status = :status AND (m = :manager OR mm = :manager)")
    List<LeaveRequest> findTwoLevelPendingLeavesForManager(
            @org.springframework.data.repository.query.Param("manager") User manager,
            @org.springframework.data.repository.query.Param("status") LeaveStatus status
    );

}