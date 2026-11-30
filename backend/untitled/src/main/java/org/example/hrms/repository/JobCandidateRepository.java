package org.example.hrms.repository;

import org.example.hrms.model.JobCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobCandidateRepository extends JpaRepository<JobCandidate, Long> {

    List<JobCandidate> findByJobOpeningIdOrderByAppliedAtDesc(Long jobOpeningId);

    List<JobCandidate> findByStageOrderByAppliedAtDesc(String stage);

    List<JobCandidate> findAllByOrderByAppliedAtDesc();

    long countByStage(String stage);
}
