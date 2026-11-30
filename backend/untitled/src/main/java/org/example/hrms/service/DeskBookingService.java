package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.DeskBookingDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.*;
import org.example.hrms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeskBookingService {

    private final WorkplaceDeskRepository deskRepository;
    private final DeskReservationRepository deskReservationRepository;
    private final MeetingRoomRepository meetingRoomRepository;
    private final RoomReservationRepository roomReservationRepository;
    private final OfficeBranchRepository branchRepository;

    @Transactional
    public List<WorkplaceDeskDTO> getDesksWithStatus(Long branchId, Integer floor, LocalDate date) {
        OfficeBranch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Office branch not found"));

        List<WorkplaceDesk> desks = (floor != null)
                ? deskRepository.findByBranchAndFloorNumber(branch, floor)
                : deskRepository.findByBranch(branch);

        if (desks.isEmpty()) {
            desks = seedDefaultDesks(branch);
        }

        LocalDate queryDate = (date != null) ? date : LocalDate.now();
        List<DeskReservation> activeReservations = deskReservationRepository
                .findByReservationDateAndStatus(queryDate, "CONFIRMED");

        Map<Long, DeskReservation> resMap = activeReservations.stream()
                .collect(Collectors.toMap(r -> r.getDesk().getId(), r -> r, (k1, k2) -> k1));

        return desks.stream().map(d -> {
            DeskReservation res = resMap.get(d.getId());
            boolean isRes = res != null;
            return WorkplaceDeskDTO.builder()
                    .id(d.getId())
                    .branchId(branch.getId())
                    .branchName(branch.getBranchName())
                    .deskCode(d.getDeskCode())
                    .floorNumber(d.getFloorNumber())
                    .deskType(d.getDeskType())
                    .status(d.getStatus())
                    .isReserved(isRes)
                    .reservedByName(isRes ? res.getEmployee().getFirstName() + " " + res.getEmployee().getLastName() : null)
                    .reservedByCode(isRes ? res.getEmployee().getEmployeeCode() : null)
                    .reservationSlot(isRes ? res.getSlot() : null)
                    .reservationId(isRes ? res.getId() : null)
                    .build();
        }).collect(Collectors.toList());
    }

    @Transactional
    public DeskReservationHistoryDTO reserveDesk(User employee, ReserveDeskRequestDTO dto) {
        WorkplaceDesk desk = deskRepository.findById(dto.getDeskId())
                .orElseThrow(() -> new ResourceNotFoundException("Desk not found"));

        LocalDate date = dto.getDate() != null ? dto.getDate() : LocalDate.now();

        if (deskReservationRepository.existsByDeskAndReservationDateAndStatus(desk, date, "CONFIRMED")) {
            throw new IllegalArgumentException("Desk " + desk.getDeskCode() + " is already reserved on " + date);
        }

        DeskReservation reservation = DeskReservation.builder()
                .employee(employee)
                .desk(desk)
                .reservationDate(date)
                .slot(dto.getSlot() != null ? dto.getSlot() : "FULL_DAY")
                .status("CONFIRMED")
                .createdAt(LocalDateTime.now())
                .build();

        DeskReservation saved = deskReservationRepository.save(reservation);

        return DeskReservationHistoryDTO.builder()
                .id(saved.getId())
                .deskId(desk.getId())
                .deskCode(desk.getDeskCode())
                .branchName(desk.getBranch().getBranchName())
                .deskType(desk.getDeskType())
                .floorNumber(desk.getFloorNumber())
                .reservationDate(saved.getReservationDate())
                .slot(saved.getSlot())
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Transactional
    public void cancelDeskReservation(Long reservationId, User employee) {
        DeskReservation res = deskReservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Desk reservation not found"));

        res.setStatus("CANCELLED");
        deskReservationRepository.save(res);
    }

    @Transactional(readOnly = true)
    public List<DeskReservationHistoryDTO> getMyDeskReservations(User employee) {
        return deskReservationRepository.findByEmployeeOrderByReservationDateDesc(employee)
                .stream().map(r -> DeskReservationHistoryDTO.builder()
                        .id(r.getId())
                        .deskId(r.getDesk().getId())
                        .deskCode(r.getDesk().getDeskCode())
                        .branchName(r.getDesk().getBranch().getBranchName())
                        .deskType(r.getDesk().getDeskType())
                        .floorNumber(r.getDesk().getFloorNumber())
                        .reservationDate(r.getReservationDate())
                        .slot(r.getSlot())
                        .status(r.getStatus())
                        .createdAt(r.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public List<MeetingRoomDTO> getMeetingRooms(Long branchId, LocalDate date) {
        OfficeBranch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Office branch not found"));

        List<MeetingRoom> rooms = meetingRoomRepository.findByBranch(branch);
        if (rooms.isEmpty()) {
            rooms = seedDefaultMeetingRooms(branch);
        }

        LocalDate qDate = date != null ? date : LocalDate.now();
        List<RoomReservation> activeRes = roomReservationRepository.findByDateAndStatus(qDate, "CONFIRMED");
        Map<Long, List<RoomReservation>> resMap = activeRes.stream().collect(Collectors.groupingBy(r -> r.getRoom().getId()));

        return rooms.stream().map(rm -> {
            List<RoomReservation> list = resMap.getOrDefault(rm.getId(), Collections.emptyList());
            List<RoomReservationDTO> dtos = list.stream().map(res -> RoomReservationDTO.builder()
                    .id(res.getId())
                    .roomId(rm.getId())
                    .roomName(rm.getRoomName())
                    .bookedByName(res.getBookedBy().getFirstName() + " " + res.getBookedBy().getLastName())
                    .date(res.getDate())
                    .startTime(res.getStartTime())
                    .endTime(res.getEndTime())
                    .meetingTitle(res.getMeetingTitle())
                    .attendeeCount(res.getAttendeeCount())
                    .status(res.getStatus())
                    .build()).collect(Collectors.toList());

            return MeetingRoomDTO.builder()
                    .id(rm.getId())
                    .branchId(branch.getId())
                    .branchName(branch.getBranchName())
                    .roomName(rm.getRoomName())
                    .capacity(rm.getCapacity())
                    .features(rm.getFeatures())
                    .status(rm.getStatus())
                    .todayReservations(dtos)
                    .build();
        }).collect(Collectors.toList());
    }

    @Transactional
    public RoomReservationDTO reserveMeetingRoom(User employee, ReserveRoomRequestDTO dto) {
        MeetingRoom room = meetingRoomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Meeting room not found"));

        RoomReservation res = RoomReservation.builder()
                .bookedBy(employee)
                .room(room)
                .date(dto.getDate() != null ? dto.getDate() : LocalDate.now())
                .startTime(dto.getStartTime() != null ? dto.getStartTime() : LocalTime.of(10, 0))
                .endTime(dto.getEndTime() != null ? dto.getEndTime() : LocalTime.of(11, 0))
                .meetingTitle(dto.getMeetingTitle() != null ? dto.getMeetingTitle() : "Sprint Planning & Sync")
                .attendeeCount(dto.getAttendeeCount() != null ? dto.getAttendeeCount() : 6)
                .status("CONFIRMED")
                .createdAt(LocalDateTime.now())
                .build();

        RoomReservation saved = roomReservationRepository.save(res);

        return RoomReservationDTO.builder()
                .id(saved.getId())
                .roomId(room.getId())
                .roomName(room.getRoomName())
                .bookedByName(employee.getFirstName() + " " + employee.getLastName())
                .date(saved.getDate())
                .startTime(saved.getStartTime())
                .endTime(saved.getEndTime())
                .meetingTitle(saved.getMeetingTitle())
                .attendeeCount(saved.getAttendeeCount())
                .status(saved.getStatus())
                .build();
    }

    private List<WorkplaceDesk> seedDefaultDesks(OfficeBranch branch) {
        List<WorkplaceDesk> list = new ArrayList<>();
        String prefix = branch.getCity().substring(0, 3).toUpperCase();

        for (int floor = 1; floor <= 2; floor++) {
            for (int d = 101; d <= 108; d++) {
                String type = (d % 3 == 0) ? "DUAL_MONITOR" : (d % 4 == 0) ? "STANDING_DESK" : "STANDARD";
                list.add(WorkplaceDesk.builder()
                        .branch(branch)
                        .deskCode(prefix + "-F" + floor + "-D" + d)
                        .floorNumber(floor)
                        .deskType(type)
                        .status("AVAILABLE")
                        .build());
            }
        }
        return deskRepository.saveAll(list);
    }

    private List<MeetingRoom> seedDefaultMeetingRooms(OfficeBranch branch) {
        List<MeetingRoom> list = new ArrayList<>();
        list.add(MeetingRoom.builder()
                .branch(branch)
                .roomName("Turing Innovation Lab")
                .capacity(12)
                .features("4K_DISPLAY, ZOOM_ROOM, WHITEBOARD, SOUNDPROOF")
                .status("AVAILABLE")
                .build());

        list.add(MeetingRoom.builder()
                .branch(branch)
                .roomName("Ada Lovelace Boardroom")
                .capacity(20)
                .features("DUAL_4K_SCREENS, CISCO_VC, EXECUTIVE_AUDIO")
                .status("AVAILABLE")
                .build());

        list.add(MeetingRoom.builder()
                .branch(branch)
                .roomName("Quantum Huddle Pod")
                .capacity(4)
                .features("4K_DISPLAY, WHITEBOARD")
                .status("AVAILABLE")
                .build());

        return meetingRoomRepository.saveAll(list);
    }
}
