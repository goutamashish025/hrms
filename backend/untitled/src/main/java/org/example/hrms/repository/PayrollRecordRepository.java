package org.example.hrms.repository;

import org.example.hrms.model.PayrollRecord;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PayrollRecordRepository extends JpaRepository<PayrollRecord, Long> {

    Optional<PayrollRecord> findByEmployeeAndMonthAndYear(User employee, int month, int year);

    List<PayrollRecord> findByMonthAndYearOrderByGrossSalaryDesc(int month, int year);

    List<PayrollRecord> findByEmployeeOrderByYearDescMonthDesc(User employee);

    @Query("SELECT COUNT(p), COALESCE(SUM(p.grossSalary), 0.0), COALESCE(SUM(p.totalDeductions), 0.0), COALESCE(SUM(p.netSalary), 0.0) " +
           "FROM PayrollRecord p WHERE p.month = :month AND p.year = :year")
    List<Object[]> getMonthlyMetrics(@Param("month") int month, @Param("year") int year);

    boolean existsByMonthAndYear(int month, int year);
}
