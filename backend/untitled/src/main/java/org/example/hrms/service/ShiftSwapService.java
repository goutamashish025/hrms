package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ShiftSwapDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.EmployeeShiftRoster;
import org.example.hrms.model.Shift;
import org.example.hrms.model.ShiftSwapRequest;
import org.example.hrms.model.User;
import org.example.hrms.repository.EmployeeShiftRosterRepository;
import org.example.hrms.repository.ShiftRepository;
import org.example.hrms.repository.ShiftSwapRequestRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShiftSwapService {

    private final ShiftSwapRequestRepository swapRepository;
    private final EmployeeShiftRosterRepository rosterRepository;
    private final UserRepository userRepository;
    private final ShiftRepository shiftRepository;

    @Transactional
    public ShiftSwapItemDTO createSwapRequest(User requester, CreateSwapRequestDTO dto) {
        EmployeeShiftRoster requesterRoster = rosterRepository.findById(dto.getRequesterRosterId())
                .orElseThrow(() -> new ResourceNotFoundException("Requester shift roster not found"));

        User targetPeer = userRepository.findById(dto.getTargetPeerId())
                .orElseThrow(() -> new ResourceNotFoundException("Target peer not found"));

        Shift targetShift = shiftRepository.findById(dto.getTargetShiftId())
                .orElseThrow(() -> new ResourceNotFoundException("Target shift not found"));

        ShiftSwapRequest req = ShiftSwapRequest.builder()
                .requester(requester)
                .requesterDate(requesterRoster.getAssignedDate())
                .requesterShift(requesterRoster.getShift())
                .targetPeer(targetPeer)
                .targetDate(dto.getTargetDate())
                .targetShift(targetShift)
                .reason(dto.getReason())
                .peerStatus("PENDING_PEER")
                .managerStatus("PENDING_MANAGER")
                .createdAt(LocalDateTime.now())
                .build();

        return toDTO(swapRepository.save(req));
    }

    @Transactional(readOnly = true)
    public List<ShiftSwapItemDTO> getMySwapRequests(User user) {
        return swapRepository.findByRequesterOrderByCreatedAtDesc(user)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ShiftSwapItemDTO> getIncomingPeerRequests(User peer) {
        return swapRepository.findByTargetPeerOrderByCreatedAtDesc(peer)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ShiftSwapItemDTO> getManagerPendingApprovals(User manager) {
        return swapRepository.findByRequester_ManagerOrderByCreatedAtDesc(manager)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public ShiftSwapItemDTO respondAsPeer(Long requestId, User peer, PeerResponseDTO dto) {
        ShiftSwapRequest req = swapRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift swap request not found"));

        if (!req.getTargetPeer().getId().equals(peer.getId())) {
            throw new IllegalArgumentException("Only assigned peer can respond to this request");
        }

        if ("ACCEPT".equalsIgnoreCase(dto.getAction())) {
            req.setPeerStatus("PEER_ACCEPTED");
        } else {
            req.setPeerStatus("PEER_DECLINED");
            req.setManagerStatus("REJECTED");
        }
        req.setPeerComment(dto.getComment());
        req.setReviewedAt(LocalDateTime.now());
        return toDTO(swapRepository.save(req));
    }

    @Transactional
    public ShiftSwapItemDTO reviewAsManager(Long requestId, User manager, ManagerApprovalDTO dto) {
        ShiftSwapRequest req = swapRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift swap request not found"));

        if ("APPROVE".equalsIgnoreCase(dto.getAction())) {
            req.setManagerStatus("APPROVED");

            // Perform atomic roster swap
            swapRosterEntries(req);
        } else {
            req.setManagerStatus("REJECTED");
        }
        req.setManagerComment(dto.getComment());
        req.setReviewedAt(LocalDateTime.now());
        return toDTO(swapRepository.save(req));
    }

    private void swapRosterEntries(ShiftSwapRequest req) {
        Optional<EmployeeShiftRoster> r1Opt = rosterRepository.findByEmployeeIdAndAssignedDate(
                req.getRequester().getId(), req.getRequesterDate());

        Optional<EmployeeShiftRoster> r2Opt = rosterRepository.findByEmployeeIdAndAssignedDate(
                req.getTargetPeer().getId(), req.getTargetDate());

        if (r1Opt.isPresent()) {
            EmployeeShiftRoster r1 = r1Opt.get();
            r1.setShift(req.getTargetShift());
            rosterRepository.save(r1);
        }

        if (r2Opt.isPresent()) {
            EmployeeShiftRoster r2 = r2Opt.get();
            r2.setShift(req.getRequesterShift());
            rosterRepository.save(r2);
        }
    }

    private ShiftSwapItemDTO toDTO(ShiftSwapRequest r) {
        return ShiftSwapItemDTO.builder()
                .id(r.getId())
                .requesterId(r.getRequester().getId())
                .requesterName(r.getRequester().getFirstName() + " " + r.getRequester().getLastName())
                .requesterCode(r.getRequester().getEmployeeCode())
                .requesterDate(r.getRequesterDate())
                .requesterShiftName(r.getRequesterShift().getName())
                .requesterShiftCode(r.getRequesterShift().getShiftCode())
                .targetPeerId(r.getTargetPeer().getId())
                .targetPeerName(r.getTargetPeer().getFirstName() + " " + r.getTargetPeer().getLastName())
                .targetPeerCode(r.getTargetPeer().getEmployeeCode())
                .targetDate(r.getTargetDate())
                .targetShiftName(r.getTargetShift().getName())
                .targetShiftCode(r.getTargetShift().getShiftCode())
                .reason(r.getReason())
                .peerStatus(r.getPeerStatus())
                .managerStatus(r.getManagerStatus())
                .peerComment(r.getPeerComment())
                .managerComment(r.getManagerComment())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
