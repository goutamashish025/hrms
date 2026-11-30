package org.example.hrms.repository;

import org.example.hrms.model.MeetingRoom;
import org.example.hrms.model.OfficeBranch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeetingRoomRepository extends JpaRepository<MeetingRoom, Long> {
    List<MeetingRoom> findByBranch(OfficeBranch branch);
}
