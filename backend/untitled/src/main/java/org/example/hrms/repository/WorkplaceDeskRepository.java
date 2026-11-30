package org.example.hrms.repository;

import org.example.hrms.model.OfficeBranch;
import org.example.hrms.model.WorkplaceDesk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkplaceDeskRepository extends JpaRepository<WorkplaceDesk, Long> {
    List<WorkplaceDesk> findByBranch(OfficeBranch branch);

    List<WorkplaceDesk> findByBranchAndFloorNumber(OfficeBranch branch, Integer floorNumber);
}
