package org.example.hrms.repository;

import org.example.hrms.model.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {

    List<Goal> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<Goal> findByEmployeeIdAndQuarter(Long employeeId, String quarter);

    List<Goal> findAllByOrderByCreatedAtDesc();
}
