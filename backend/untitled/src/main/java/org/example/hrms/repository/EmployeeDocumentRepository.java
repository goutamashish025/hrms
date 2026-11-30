package org.example.hrms.repository;

import org.example.hrms.model.EmployeeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeDocumentRepository extends JpaRepository<EmployeeDocument, Long> {

    List<EmployeeDocument> findByEmployeeIdOrderByUploadedAtDesc(Long employeeId);

    List<EmployeeDocument> findByStatusOrderByUploadedAtDesc(String status);

    List<EmployeeDocument> findAllByOrderByUploadedAtDesc();
}
