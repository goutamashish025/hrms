package org.example.hrms.repository;

import org.example.hrms.model.CompOffGrant;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CompOffGrantRepository extends JpaRepository<CompOffGrant, Long> {

    List<CompOffGrant> findByEmployeeOrderByWorkedDateDesc(User employee);

    List<CompOffGrant> findByStatusOrderByAppliedAtDesc(String status);

    @Query("SELECT c FROM CompOffGrant c JOIN FETCH c.employee e LEFT JOIN e.manager m LEFT JOIN m.manager mm WHERE c.status = 'PENDING' AND (m = :manager OR mm = :manager OR e.department = :department)")
    List<CompOffGrant> findPendingForManagerOrDept(@Param("manager") User manager, @Param("department") String department);
}
