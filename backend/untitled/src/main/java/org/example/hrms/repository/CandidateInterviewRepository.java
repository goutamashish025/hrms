package org.example.hrms.repository;

import org.example.hrms.model.CandidateInterview;
import org.example.hrms.model.JobOpening;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateInterviewRepository extends JpaRepository<CandidateInterview, Long> {

    List<CandidateInterview> findByJobOpeningOrderByScheduledAtDesc(JobOpening jobOpening);

    List<CandidateInterview> findByStage(String stage);
}
