package org.example.hrms.repository;

import org.example.hrms.model.PeerKudo;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PeerKudoRepository extends JpaRepository<PeerKudo, Long> {

    List<PeerKudo> findAllByOrderByCreatedAtDesc();

    List<PeerKudo> findByReceiverOrderByCreatedAtDesc(User receiver);

    @Query("SELECT COALESCE(SUM(k.pointsAwarded), 0) FROM PeerKudo k WHERE k.receiver = :user")
    Integer sumPointsByReceiver(User user);
}
