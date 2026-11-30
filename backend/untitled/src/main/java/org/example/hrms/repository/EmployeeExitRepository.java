package org.example.hrms.repository;

import org.example.hrms.model.EmployeeExit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeExitRepository extends JpaRepository<EmployeeExit, Long> {

    List<EmployeeExit> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    Optional<EmployeeExit> findFirstByEmployeeIdAndStatusNot(Long employeeId, String status);

    List<EmployeeExit> findByStatusOrderByCreatedAtDesc(String status);

    List<EmployeeExit> findAllByOrderByCreatedAtDesc();
}
