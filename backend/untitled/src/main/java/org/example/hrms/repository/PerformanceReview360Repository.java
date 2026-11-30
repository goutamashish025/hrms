package org.example.hrms.repository;

import org.example.hrms.model.PerformanceReview360;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PerformanceReview360Repository extends JpaRepository<PerformanceReview360, Long> {

    List<PerformanceReview360> findByRevieweeOrderByCreatedAtDesc(User reviewee);

    List<PerformanceReview360> findByReviewerOrderByCreatedAtDesc(User reviewer);

    List<PerformanceReview360> findByRevieweeAndReviewCycle(User reviewee, String reviewCycle);

    List<PerformanceReview360> findByReviewerAndStatus(User reviewer, String status);
}
