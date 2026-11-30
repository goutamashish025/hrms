package org.example.hrms.repository;

import org.example.hrms.model.OfficeBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OfficeBranchRepository extends JpaRepository<OfficeBranch, Long> {

    List<OfficeBranch> findAllByOrderByIsHqDescCityAsc();
}
