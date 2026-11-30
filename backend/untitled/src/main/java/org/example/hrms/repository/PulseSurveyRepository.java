package org.example.hrms.repository;

import org.example.hrms.model.PulseSurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PulseSurveyRepository extends JpaRepository<PulseSurvey, Long> {

    List<PulseSurvey> findByActiveTrueOrderByCreatedAtDesc();

    List<PulseSurvey> findAllByOrderByCreatedAtDesc();
}
