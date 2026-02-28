package com.athari.raqami.dto.certificate;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateResponse {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String issuerName;
    private String issueDate;
    private String fileUrl;
    private String fileType;
    private String fileName;
    private Boolean isPublic;
    private Long userId;
    private String ownerName;
    private String schoolName;
    private LocalDateTime createdAt;
    private Double averageRating;
    private int evaluationCount;
}
