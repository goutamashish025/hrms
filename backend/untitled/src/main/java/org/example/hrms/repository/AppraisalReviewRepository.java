package org.example.hrms.repository;

import org.example.hrms.model.AppraisalReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppraisalReviewRepository extends JpaRepository<AppraisalReview, Long> {

    List<AppraisalReview> findByEmployeeIdOrderByCycleYearDesc(Long employeeId);

    Optional<AppraisalReview> findByEmployeeIdAndCycleYear(Long employeeId, int cycleYear);

    List<AppraisalReview> findByCycleYearOrderByFinalScoreDesc(int cycleYear);

    List<AppraisalReview> findByStatus(String status);
}
