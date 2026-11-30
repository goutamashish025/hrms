package org.example.hrms.repository;

import org.example.hrms.model.RewardRedemption;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RewardRedemptionRepository extends JpaRepository<RewardRedemption, Long> {
    List<RewardRedemption> findByEmployeeOrderByRedeemedAtDesc(User employee);

    @org.springframework.data.jpa.repository.Query("SELECT COALESCE(SUM(r.pointsSpent), 0) FROM RewardRedemption r WHERE r.employee = :user")
    Integer sumPointsSpentByEmployee(User user);
}
