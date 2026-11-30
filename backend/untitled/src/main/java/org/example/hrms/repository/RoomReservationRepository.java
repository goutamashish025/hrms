package org.example.hrms.repository;

import org.example.hrms.model.MeetingRoom;
import org.example.hrms.model.RoomReservation;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RoomReservationRepository extends JpaRepository<RoomReservation, Long> {

    List<RoomReservation> findByDateAndStatus(LocalDate date, String status);

    List<RoomReservation> findByBookedByOrderByDateDesc(User bookedBy);

    List<RoomReservation> findByRoomAndDateAndStatus(MeetingRoom room, LocalDate date, String status);
}
