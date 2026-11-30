package org.example.hrms.repository;

import org.example.hrms.model.HelpdeskTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HelpdeskTicketRepository extends JpaRepository<HelpdeskTicket, Long> {

    Optional<HelpdeskTicket> findByTicketNumber(String ticketNumber);

    List<HelpdeskTicket> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);

    List<HelpdeskTicket> findByAssignedToIdOrderByCreatedAtDesc(Long assignedToId);

    @Query("SELECT t FROM HelpdeskTicket t WHERE " +
           "(:category IS NULL OR :category = '' OR t.category = :category) AND " +
           "(:status IS NULL OR :status = '' OR t.status = :status) AND " +
           "(:priority IS NULL OR :priority = '' OR t.priority = :priority) " +
           "ORDER BY t.createdAt DESC")
    List<HelpdeskTicket> filterTickets(
            @Param("category") String category,
            @Param("status") String status,
            @Param("priority") String priority
    );

    long countByStatus(String status);
}
