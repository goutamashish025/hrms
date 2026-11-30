package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.DocumentDTOs.*;
import org.example.hrms.model.EmployeeDocument;
import org.example.hrms.model.User;
import org.example.hrms.repository.EmployeeDocumentRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final EmployeeDocumentRepository documentRepository;
    private final UserRepository userRepository;

    private final Path uploadDir = Paths.get("uploads", "documents");

    @PostConstruct
    public void init() {
        try {
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
        } catch (IOException e) {
            log.error("Could not create upload directory: {}", e.getMessage());
        }

        // Seed sample documents if table is empty
        if (documentRepository.count() == 0) {
            seedSampleDocuments();
        }
    }

    private void seedSampleDocuments() {
        try {
            List<User> users = userRepository.findAll();
            if (users.isEmpty()) return;

            // Seed documents for first 15 employees (including Goutam, Neha, Shubham, Mehul)
            List<User> sampleUsers = users.subList(0, Math.min(users.size(), 15));

            String[] docTypes = {"AADHAAR_CARD", "PAN_CARD", "DEGREE_CERTIFICATE", "OFFER_LETTER"};

            for (User u : sampleUsers) {
                for (String dt : docTypes) {
                    String cleanName = u.getFirstName().toLowerCase() + "_" + dt.toLowerCase() + ".pdf";
                    EmployeeDocument doc = EmployeeDocument.builder()
                            .employee(u)
                            .docType(dt)
                            .fileName(cleanName)
                            .originalFileName(cleanName)
                            .contentType("application/pdf")
                            .fileSize(245000L + (u.getId() * 1234L))
                            .storagePath("simulated/" + cleanName)
                            .status(u.getId() % 3 == 0 ? "PENDING_VERIFICATION" : "VERIFIED")
                            .verificationNotes(u.getId() % 3 == 0 ? "Awaiting HR review" : "Verified against Government portal records")
                            .verifiedAt(u.getId() % 3 == 0 ? null : LocalDateTime.now().minusDays(u.getId()))
                            .uploadedAt(LocalDateTime.now().minusDays(10 + u.getId()))
                            .build();
                    documentRepository.save(doc);
                }
            }
            log.info("Seeded initial employee documents.");
        } catch (Exception e) {
            log.warn("Failed to seed sample documents: {}", e.getMessage());
        }
    }

    public List<DocumentItemDTO> getMyDocuments(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        return documentRepository.findByEmployeeIdOrderByUploadedAtDesc(user.getId())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DocumentItemDTO> getAllDocuments(String status, Long employeeId) {
        List<EmployeeDocument> docs;
        if (employeeId != null) {
            docs = documentRepository.findByEmployeeIdOrderByUploadedAtDesc(employeeId);
        } else if (status != null && !status.trim().isEmpty() && !status.equalsIgnoreCase("ALL")) {
            docs = documentRepository.findByStatusOrderByUploadedAtDesc(status.toUpperCase());
        } else {
            docs = documentRepository.findAllByOrderByUploadedAtDesc();
        }
        return docs.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Transactional
    public DocumentItemDTO uploadDocument(MultipartFile file, String docType, Long employeeId, String uploaderEmail) {
        User targetEmployee;
        if (employeeId != null) {
            targetEmployee = userRepository.findById(employeeId)
                    .orElseThrow(() -> new RuntimeException("Target employee not found"));
        } else {
            targetEmployee = userRepository.findByEmail(uploaderEmail)
                    .orElseThrow(() -> new RuntimeException("Uploader not found"));
        }

        String originalName = file != null ? file.getOriginalFilename() : (docType.toLowerCase() + ".pdf");
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }
        String uniqueFileName = UUID.randomUUID().toString() + extension;
        String storagePath = uploadDir.resolve(uniqueFileName).toString();

        long size = 0L;
        String contentType = "application/pdf";

        if (file != null && !file.isEmpty()) {
            try {
                Files.copy(file.getInputStream(), Paths.get(storagePath), StandardCopyOption.REPLACE_EXISTING);
                size = file.getSize();
                contentType = file.getContentType();
            } catch (IOException e) {
                log.error("Failed to store file on disk: {}", e.getMessage());
            }
        }

        EmployeeDocument doc = EmployeeDocument.builder()
                .employee(targetEmployee)
                .docType(docType)
                .fileName(originalName)
                .originalFileName(originalName)
                .contentType(contentType)
                .fileSize(size > 0 ? size : 150000L)
                .storagePath(storagePath)
                .status("PENDING_VERIFICATION")
                .uploadedAt(LocalDateTime.now())
                .build();

        EmployeeDocument saved = documentRepository.save(doc);
        return mapToDTO(saved);
    }

    @Transactional
    public DocumentItemDTO verifyDocument(Long id, VerifyDocumentRequest req, String hrEmail) {
        EmployeeDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found with id: " + id));

        User hrUser = userRepository.findByEmail(hrEmail).orElse(null);

        doc.setStatus(req.getStatus().toUpperCase());
        doc.setVerificationNotes(req.getNotes());
        doc.setVerifiedBy(hrUser);
        doc.setVerifiedAt(LocalDateTime.now());

        EmployeeDocument updated = documentRepository.save(doc);
        return mapToDTO(updated);
    }

    @Transactional
    public void deleteDocument(Long id) {
        documentRepository.deleteById(id);
    }

    private DocumentItemDTO mapToDTO(EmployeeDocument d) {
        String empName = (d.getEmployee().getFirstName() + " " + d.getEmployee().getLastName()).trim();
        String verifierName = d.getVerifiedBy() != null ?
                (d.getVerifiedBy().getFirstName() + " " + d.getVerifiedBy().getLastName()).trim() : null;

        return DocumentItemDTO.builder()
                .id(d.getId())
                .employeeId(d.getEmployee().getId())
                .employeeCode(d.getEmployee().getEmployeeCode())
                .employeeName(empName)
                .department(d.getEmployee().getDepartment())
                .docType(d.getDocType())
                .fileName(d.getFileName())
                .originalFileName(d.getOriginalFileName())
                .contentType(d.getContentType())
                .fileSize(d.getFileSize())
                .status(d.getStatus())
                .verificationNotes(d.getVerificationNotes())
                .verifiedByName(verifierName)
                .verifiedAt(d.getVerifiedAt())
                .uploadedAt(d.getUploadedAt())
                .build();
    }
}
