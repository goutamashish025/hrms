package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.HelpdeskDTOs.*;
import org.example.hrms.model.HelpdeskTicket;
import org.example.hrms.model.TicketComment;
import org.example.hrms.model.User;
import org.example.hrms.repository.HelpdeskTicketRepository;
import org.example.hrms.repository.TicketCommentRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HelpdeskService {

    private final HelpdeskTicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;
    private final UserRepository userRepository;

    @PostConstruct
    public void init() {
        if (ticketRepository.count() == 0) {
            seedSampleTickets();
        }
    }

    private void seedSampleTickets() {
        try {
            List<User> users = userRepository.findAll();
            if (users.size() < 2) return;

            User emp1 = users.get(0);
            User hrAdmin = users.get(1);

            HelpdeskTicket t1 = HelpdeskTicket.builder()
                    .ticketNumber("TKT-2026-001")
                    .title("VPN Gateway connection timeout on macOS Sequoia")
                    .category("IT_HARDWARE")
                    .priority("HIGH")
                    .status("IN_PROGRESS")
                    .requester(emp1)
                    .assignedTo(hrAdmin)
                    .description("Whenever I connect to the corporate WireGuard VPN tunnel from home, DNS resolution drops after 10 minutes. Requires IT network assistance.")
                    .createdAt(LocalDateTime.now().minusDays(2))
                    .updatedAt(LocalDateTime.now().minusHours(3))
                    .build();

            HelpdeskTicket t2 = HelpdeskTicket.builder()
                    .ticketNumber("TKT-2026-002")
                    .title("November 2026 Form 16 & TDS Exemption query")
                    .category("PAYROLL_ISSUE")
                    .priority("MEDIUM")
                    .status("RESOLVED")
                    .requester(emp1)
                    .assignedTo(hrAdmin)
                    .description("I recently uploaded my 80C investment proofs for ELSS. Please confirm if tax deduction was recalibrated in this month's payslip.")
                    .resolutionNotes("Verified 80C proof submission. TDS revised from next pay cycle.")
                    .createdAt(LocalDateTime.now().minusDays(5))
                    .updatedAt(LocalDateTime.now().minusDays(1))
                    .resolvedAt(LocalDateTime.now().minusDays(1))
                    .build();

            HelpdeskTicket t3 = HelpdeskTicket.builder()
                    .ticketNumber("TKT-2026-003")
                    .title("Request for secondary 27\" external 4K monitor")
                    .category("IT_HARDWARE")
                    .priority("LOW")
                    .status("OPEN")
                    .requester(emp1)
                    .description("Requesting dual-monitor setup for Cloud microservices architecture diagrams and local Docker profiling.")
                    .createdAt(LocalDateTime.now().minusHours(5))
                    .updatedAt(LocalDateTime.now().minusHours(5))
                    .build();

            ticketRepository.saveAll(List.of(t1, t2, t3));

            // Seed comments for t1
            TicketComment c1 = TicketComment.builder()
                    .ticket(t1)
                    .author(emp1)
                    .message("Logs have been uploaded to IT slack channel. Issue reproduces consistently on home Wi-Fi.")
                    .internalOnly(false)
                    .createdAt(LocalDateTime.now().minusDays(1).minusHours(4))
                    .build();

            TicketComment c2 = TicketComment.builder()
                    .ticket(t1)
                    .author(hrAdmin)
                    .message("We pushed an updated WireGuard profile to your company laptop via MDM. Please reboot and verify.")
                    .internalOnly(false)
                    .createdAt(LocalDateTime.now().minusHours(3))
                    .build();

            commentRepository.saveAll(List.of(c1, c2));

            log.info("Seeded initial helpdesk tickets and comments.");
        } catch (Exception e) {
            log.warn("Failed to seed helpdesk: {}", e.getMessage());
        }
    }

    public HelpdeskStatsDTO getStats() {
        long total = ticketRepository.count();
        long open = ticketRepository.countByStatus("OPEN");
        long inProg = ticketRepository.countByStatus("IN_PROGRESS");
        long resolved = ticketRepository.countByStatus("RESOLVED") + ticketRepository.countByStatus("CLOSED");
        long urgent = ticketRepository.findAll().stream()
                .filter(t -> "HIGH".equalsIgnoreCase(t.getPriority()) || "URGENT".equalsIgnoreCase(t.getPriority()))
                .count();

        return HelpdeskStatsDTO.builder()
                .totalTickets(total)
                .openTickets(open)
                .inProgressTickets(inProg)
                .resolvedTickets(resolved)
                .urgentTickets(urgent)
                .build();
    }

    public List<TicketSummaryDTO> getAllTickets(String category, String status, String priority) {
        String cat = (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("ALL")) ? null : category.trim();
        String stat = (status == null || status.trim().isEmpty() || status.equalsIgnoreCase("ALL")) ? null : status.trim();
        String prio = (priority == null || priority.trim().isEmpty() || priority.equalsIgnoreCase("ALL")) ? null : priority.trim();

        return ticketRepository.filterTickets(cat, stat, prio)
                .stream()
                .map(this::mapToSummaryDTO)
                .collect(Collectors.toList());
    }

    public List<TicketSummaryDTO> getMyTickets(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + userEmail));

        return ticketRepository.findByRequesterIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToSummaryDTO)
                .collect(Collectors.toList());
    }

    public TicketDetailDTO getTicketDetail(Long id, String userEmail, String userRole) {
        HelpdeskTicket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));

        boolean isStaff = "HR_MANAGER".equalsIgnoreCase(userRole) || "ADMIN".equalsIgnoreCase(userRole);

        List<TicketComment> comments = isStaff ?
                commentRepository.findByTicketIdOrderByCreatedAtAsc(id) :
                commentRepository.findByTicketIdAndInternalOnlyFalseOrderByCreatedAtAsc(id);

        List<CommentDTO> commentDTOs = comments.stream()
                .map(c -> {
                    String authorName = (c.getAuthor().getFirstName() + " " + c.getAuthor().getLastName()).trim();
                    return CommentDTO.builder()
                            .id(c.getId())
                            .authorId(c.getAuthor().getId())
                            .authorName(authorName)
                            .authorRole(c.getAuthor().getRole() != null ? c.getAuthor().getRole().name() : "EMPLOYEE")
                            .message(c.getMessage())
                            .internalOnly(c.isInternalOnly())
                            .createdAt(c.getCreatedAt())
                            .build();
                })
                .collect(Collectors.toList());

        String reqName = (ticket.getRequester().getFirstName() + " " + ticket.getRequester().getLastName()).trim();
        String assigneeName = ticket.getAssignedTo() != null ?
                (ticket.getAssignedTo().getFirstName() + " " + ticket.getAssignedTo().getLastName()).trim() : null;

        return TicketDetailDTO.builder()
                .id(ticket.getId())
                .ticketNumber(ticket.getTicketNumber())
                .title(ticket.getTitle())
                .category(ticket.getCategory())
                .priority(ticket.getPriority())
                .status(ticket.getStatus())
                .requesterId(ticket.getRequester().getId())
                .requesterName(reqName)
                .requesterCode(ticket.getRequester().getEmployeeCode())
                .requesterDept(ticket.getRequester().getDepartment())
                .assignedToId(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getId() : null)
                .assignedToName(assigneeName)
                .description(ticket.getDescription())
                .resolutionNotes(ticket.getResolutionNotes())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .comments(commentDTOs)
                .build();
    }

    @Transactional
    public TicketSummaryDTO createTicket(CreateTicketRequest req, String userEmail) {
        User requester = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + userEmail));

        long count = ticketRepository.count() + 1;
        String ticketNumber = String.format("TKT-2026-%03d", count);

        HelpdeskTicket ticket = HelpdeskTicket.builder()
                .ticketNumber(ticketNumber)
                .title(req.getTitle().trim())
                .category(req.getCategory().toUpperCase().trim())
                .priority(req.getPriority() != null ? req.getPriority().toUpperCase().trim() : "MEDIUM")
                .status("OPEN")
                .requester(requester)
                .description(req.getDescription().trim())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        HelpdeskTicket saved = ticketRepository.save(ticket);
        return mapToSummaryDTO(saved);
    }

    @Transactional
    public TicketDetailDTO updateTicketStatus(Long id, UpdateTicketStatusRequest req, String responderEmail) {
        HelpdeskTicket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));

        if (req.getStatus() != null && !req.getStatus().trim().isEmpty()) {
            ticket.setStatus(req.getStatus().toUpperCase().trim());
            if ("RESOLVED".equalsIgnoreCase(req.getStatus()) || "CLOSED".equalsIgnoreCase(req.getStatus())) {
                ticket.setResolvedAt(LocalDateTime.now());
            }
        }

        if (req.getAssignedToId() != null) {
            User assignee = userRepository.findById(req.getAssignedToId()).orElse(null);
            ticket.setAssignedTo(assignee);
        }

        if (req.getResolutionNotes() != null) {
            ticket.setResolutionNotes(req.getResolutionNotes());
        }

        ticket.setUpdatedAt(LocalDateTime.now());
        HelpdeskTicket updated = ticketRepository.save(ticket);
        return getTicketDetail(updated.getId(), responderEmail, "ADMIN");
    }

    @Transactional
    public CommentDTO addComment(Long ticketId, AddCommentRequest req, String authorEmail) {
        HelpdeskTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new RuntimeException("Author not found with email: " + authorEmail));

        TicketComment comment = TicketComment.builder()
                .ticket(ticket)
                .author(author)
                .message(req.getMessage().trim())
                .internalOnly(req.isInternalOnly())
                .createdAt(LocalDateTime.now())
                .build();

        TicketComment saved = commentRepository.save(comment);

        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);

        String authorName = (author.getFirstName() + " " + author.getLastName()).trim();
        return CommentDTO.builder()
                .id(saved.getId())
                .authorId(author.getId())
                .authorName(authorName)
                .authorRole(author.getRole() != null ? author.getRole().name() : "EMPLOYEE")
                .message(saved.getMessage())
                .internalOnly(saved.isInternalOnly())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    private TicketSummaryDTO mapToSummaryDTO(HelpdeskTicket t) {
        String reqName = (t.getRequester().getFirstName() + " " + t.getRequester().getLastName()).trim();
        String assigneeName = t.getAssignedTo() != null ?
                (t.getAssignedTo().getFirstName() + " " + t.getAssignedTo().getLastName()).trim() : null;

        return TicketSummaryDTO.builder()
                .id(t.getId())
                .ticketNumber(t.getTicketNumber())
                .title(t.getTitle())
                .category(t.getCategory())
                .priority(t.getPriority())
                .status(t.getStatus())
                .requesterId(t.getRequester().getId())
                .requesterName(reqName)
                .requesterCode(t.getRequester().getEmployeeCode())
                .requesterDept(t.getRequester().getDepartment())
                .assignedToId(t.getAssignedTo() != null ? t.getAssignedTo().getId() : null)
                .assignedToName(assigneeName)
                .description(t.getDescription())
                .resolutionNotes(t.getResolutionNotes())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .resolvedAt(t.getResolvedAt())
                .build();
    }
}
