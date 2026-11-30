package org.example.hrms.repository;

import org.example.hrms.model.OfficialLetter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OfficialLetterRepository extends JpaRepository<OfficialLetter, Long> {

    List<OfficialLetter> findByEmployeeIdOrderByIssuedAtDesc(Long employeeId);

    Optional<OfficialLetter> findByReferenceNumber(String referenceNumber);

    List<OfficialLetter> findAllByOrderByIssuedAtDesc();
}
