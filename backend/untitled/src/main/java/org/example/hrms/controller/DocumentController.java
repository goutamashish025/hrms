package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.DocumentDTOs.*;
import org.example.hrms.service.DocumentService;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class DocumentController {

    private final DocumentService documentService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Get logged-in employee's documents
    @GetMapping("/my-documents")
    public ApiResponse<List<DocumentItemDTO>> getMyDocuments() {
        List<DocumentItemDTO> docs = documentService.getMyDocuments(getLoggedInEmail());
        return new ApiResponse<>("success", "Documents retrieved successfully", docs);
    }

    // 2. Get all documents (HR / ADMIN ONLY)
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<List<DocumentItemDTO>> getAllDocuments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long employeeId
    ) {
        List<DocumentItemDTO> docs = documentService.getAllDocuments(status, employeeId);
        return new ApiResponse<>("success", "All documents retrieved successfully", docs);
    }

    // 3. Upload document (Supports multipart file or metadata upload)
    @PostMapping(value = "/upload", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ApiResponse<DocumentItemDTO> uploadDocument(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam("docType") String docType,
            @RequestParam(value = "employeeId", required = false) Long employeeId
    ) {
        DocumentItemDTO item = documentService.uploadDocument(file, docType, employeeId, getLoggedInEmail());
        return new ApiResponse<>("success", "Document uploaded successfully", item);
    }

    // 4. Verify or Reject Document (HR / ADMIN ONLY)
    @PostMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<DocumentItemDTO> verifyDocument(
            @PathVariable Long id,
            @RequestBody VerifyDocumentRequest request
    ) {
        DocumentItemDTO verified = documentService.verifyDocument(id, request, getLoggedInEmail());
        return new ApiResponse<>("success", "Document status updated to " + verified.getStatus(), verified);
    }

    // 5. Delete document
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<Void> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return new ApiResponse<>("success", "Document deleted successfully", null);
    }
}
