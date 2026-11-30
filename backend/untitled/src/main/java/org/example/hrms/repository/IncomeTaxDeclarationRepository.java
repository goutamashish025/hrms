package org.example.hrms.repository;

import org.example.hrms.model.IncomeTaxDeclaration;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IncomeTaxDeclarationRepository extends JpaRepository<IncomeTaxDeclaration, Long> {

    Optional<IncomeTaxDeclaration> findByEmployeeAndFinancialYear(User employee, String financialYear);

    Optional<IncomeTaxDeclaration> findTopByEmployeeOrderByUpdatedAtDesc(User employee);
}
