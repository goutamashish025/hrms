package org.example.hrms.repository;

import org.example.hrms.model.SalaryIncrement;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalaryIncrementRepository extends JpaRepository<SalaryIncrement, Long> {

    List<SalaryIncrement> findByEmployeeOrderByEffectiveDateDesc(User employee);

    List<SalaryIncrement> findByEmployeeIdOrderByEffectiveDateDesc(Long employeeId);

    Optional<SalaryIncrement> findTopByEmployeeOrderByEffectiveDateDesc(User employee);

    Optional<SalaryIncrement> findTopByEmployeeAndEffectiveDateLessThanEqualOrderByEffectiveDateDesc(User employee, LocalDate date);
}
