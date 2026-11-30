package org.example.hrms.repository;

import org.example.hrms.model.SecurityAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityAuditLogRepository extends JpaRepository<SecurityAuditLog, Long> {

    List<SecurityAuditLog> findTop100ByOrderByTimestampDesc();

    List<SecurityAuditLog> findByActionTypeOrderByTimestampDesc(String actionType);
}
