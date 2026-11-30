package org.example.hrms.repository;

import org.example.hrms.model.SuccessionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuccessionPlanRepository extends JpaRepository<SuccessionPlan, Long> {

    List<SuccessionPlan> findAllByOrderByCreatedAtDesc();

    List<SuccessionPlan> findByDepartment(String department);
}
