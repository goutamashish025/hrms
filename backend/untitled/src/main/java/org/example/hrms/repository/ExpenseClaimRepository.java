package org.example.hrms.repository;

import org.example.hrms.model.ExpenseClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseClaimRepository extends JpaRepository<ExpenseClaim, Long> {

    List<ExpenseClaim> findByEmployeeIdOrderByExpenseDateDesc(Long employeeId);

    List<ExpenseClaim> findByStatusOrderByCreatedAtDesc(String status);

    List<ExpenseClaim> findByEmployeeManagerIdAndStatusOrderByCreatedAtDesc(Long managerId, String status);

    List<ExpenseClaim> findByStatusAndCategoryOrderByCreatedAtDesc(String status, String category);

    List<ExpenseClaim> findAllByOrderByCreatedAtDesc();
}
