package org.example.hrms.repository;

import org.example.hrms.model.OnboardingTask;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OnboardingTaskRepository extends JpaRepository<OnboardingTask, Long> {

    List<OnboardingTask> findByEmployeeOrderByDueDayOffsetAsc(User employee);

    List<OnboardingTask> findByEmployeeAndCompleted(User employee, Boolean completed);

    long countByEmployeeAndCompleted(User employee, Boolean completed);

    long countByEmployee(User employee);
}
