package org.example.hrms.repository;

import org.example.hrms.model.CourseEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollment, Long> {

    List<CourseEnrollment> findByEmployeeIdOrderByEnrolledAtDesc(Long employeeId);

    Optional<CourseEnrollment> findByCourseIdAndEmployeeId(Long courseId, Long employeeId);

    List<CourseEnrollment> findByCourseIdOrderByEnrolledAtDesc(Long courseId);

    long countByEmployeeIdAndStatus(Long employeeId, String status);

    long countByStatus(String status);
}
