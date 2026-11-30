package org.example.hrms.repository;

import org.example.hrms.model.ReportingAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportingAuditRepository extends JpaRepository<ReportingAudit, Long> {

    List<ReportingAudit> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<ReportingAudit> findAllByOrderByCreatedAtDesc();
}
