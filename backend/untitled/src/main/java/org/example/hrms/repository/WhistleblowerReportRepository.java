package org.example.hrms.repository;

import org.example.hrms.model.WhistleblowerReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WhistleblowerReportRepository extends JpaRepository<WhistleblowerReport, Long> {

    Optional<WhistleblowerReport> findByCaseToken(String caseToken);
}
