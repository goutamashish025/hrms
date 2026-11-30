package org.example.hrms.attendance.repository;
import org.example.hrms.attendance.entity.WorkRequest;
import org.example.hrms.attendance.enums.WorkRequestStatus;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkRequestRepository extends JpaRepository<WorkRequest, Long> {

    List<WorkRequest> findByEmployee(User employee);

    List<WorkRequest> findByEmployee_ManagerAndStatus(User manager, WorkRequestStatus status);

    List<WorkRequest> findByEmployee_Manager(User manager);

    List<WorkRequest> findByEmployeeIn(List<User> employees);

    List<WorkRequest> findByEmployeeInAndStatus(List<User> employees, WorkRequestStatus status);

    Optional<WorkRequest> findByEmployeeAndDateAndStatus(User employee,
                                                         LocalDate date,
                                                         WorkRequestStatus status);

    @org.springframework.data.jpa.repository.Query("SELECT wr FROM WorkRequest wr JOIN FETCH wr.employee e WHERE wr.status = :status AND wr.date = :date")
    List<WorkRequest> findActiveWorkRequestsOnDate(
            @org.springframework.data.repository.query.Param("status") WorkRequestStatus status,
            @org.springframework.data.repository.query.Param("date") LocalDate date
    );

    @org.springframework.data.jpa.repository.Query("SELECT wr FROM WorkRequest wr JOIN FETCH wr.employee e LEFT JOIN e.manager m LEFT JOIN m.manager mm WHERE wr.status = :status AND (m = :manager OR mm = :manager)")
    List<WorkRequest> findTwoLevelPendingRequestsForManager(
            @org.springframework.data.repository.query.Param("manager") User manager,
            @org.springframework.data.repository.query.Param("status") WorkRequestStatus status
    );
}


