package org.example.hrms.repository;

import org.example.hrms.model.AttendancePunchRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttendancePunchRepository extends JpaRepository<AttendancePunchRecord, Long> {

    List<AttendancePunchRecord> findByEmployeeIdOrderByPunchTimeDesc(Long employeeId);

    List<AttendancePunchRecord> findAllByOrderByPunchTimeDesc();
}
