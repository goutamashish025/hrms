package org.example.hrms.repository;

import org.example.hrms.model.DeskReservation;
import org.example.hrms.model.User;
import org.example.hrms.model.WorkplaceDesk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DeskReservationRepository extends JpaRepository<DeskReservation, Long> {

    List<DeskReservation> findByReservationDateAndStatus(LocalDate date, String status);

    List<DeskReservation> findByEmployeeOrderByReservationDateDesc(User employee);

    Optional<DeskReservation> findByDeskAndReservationDateAndStatus(WorkplaceDesk desk, LocalDate date, String status);

    boolean existsByDeskAndReservationDateAndStatus(WorkplaceDesk desk, LocalDate date, String status);
}
