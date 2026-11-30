package org.example.hrms.repository;

import org.example.hrms.model.AttendanceRegularization;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRegularizationRepository extends JpaRepository<AttendanceRegularization, Long> {

    List<AttendanceRegularization> findByEmployeeOrderByRegularizationDateDesc(User employee);

    List<AttendanceRegularization> findByStatusOrderByAppliedAtDesc(String status);

    List<AttendanceRegularization> findByEmployee_ManagerAndStatusOrderByAppliedAtDesc(User manager, String status);

    Optional<AttendanceRegularization> findByEmployeeAndRegularizationDate(User employee, LocalDate date);

    @Query("SELECT r FROM AttendanceRegularization r JOIN FETCH r.employee e LEFT JOIN e.manager m LEFT JOIN m.manager mm WHERE r.status = 'PENDING' AND (m = :manager OR mm = :manager OR e.department = :department)")
    List<AttendanceRegularization> findPendingForManagerOrDept(@Param("manager") User manager, @Param("department") String department);
}
