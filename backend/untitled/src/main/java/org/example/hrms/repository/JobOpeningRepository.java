package org.example.hrms.repository;

import org.example.hrms.model.JobOpening;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobOpeningRepository extends JpaRepository<JobOpening, Long> {

    Optional<JobOpening> findByJobCode(String jobCode);

    List<JobOpening> findByStatusOrderByCreatedAtDesc(String status);

    List<JobOpening> findByDepartmentOrderByCreatedAtDesc(String department);

    List<JobOpening> findAllByOrderByCreatedAtDesc();
}
