package org.example.hrms.repository;

import org.example.hrms.model.ShiftSwapRequest;
import org.example.hrms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShiftSwapRequestRepository extends JpaRepository<ShiftSwapRequest, Long> {

    List<ShiftSwapRequest> findByRequesterOrderByCreatedAtDesc(User requester);

    List<ShiftSwapRequest> findByTargetPeerOrderByCreatedAtDesc(User targetPeer);

    List<ShiftSwapRequest> findByTargetPeerAndPeerStatusOrderByCreatedAtDesc(User targetPeer, String peerStatus);

    List<ShiftSwapRequest> findByRequester_ManagerAndPeerStatusAndManagerStatusOrderByCreatedAtDesc(
            User manager, String peerStatus, String managerStatus
    );

    List<ShiftSwapRequest> findByRequester_ManagerOrderByCreatedAtDesc(User manager);
}
