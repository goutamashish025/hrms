package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDateTime;

public class DocumentDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DocumentItemDTO {
        private Long id;
        private Long employeeId;
        private String employeeCode;
        private String employeeName;
        private String department;
        private String docType;
        private String fileName;
        private String originalFileName;
        private String contentType;
        private Long fileSize;
        private String status;
        private String verificationNotes;
        private String verifiedByName;
        private LocalDateTime verifiedAt;
        private LocalDateTime uploadedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VerifyDocumentRequest {
        private String status; // VERIFIED, REJECTED
        private String notes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UploadDocumentMetaRequest {
        private Long employeeId; // optional, defaults to logged in user
        private String docType;
        private String fileName;
        private String notes;
    }
}
