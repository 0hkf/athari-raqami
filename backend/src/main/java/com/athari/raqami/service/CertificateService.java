package com.athari.raqami.service;

import com.athari.raqami.dto.certificate.*;
import com.athari.raqami.entity.*;
import com.athari.raqami.exception.BusinessException;
import com.athari.raqami.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final S3Service s3Service;

    private static final List<String> ALLOWED_TYPES = List.of("image/jpeg", "image/png", "image/webp",
            "application/pdf");

    @Transactional
    public CertificateResponse create(CertificateRequest request, String userEmail) {
        User user = getUser(userEmail);
        Certificate cert = Certificate.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .issuerName(request.getIssuerName())
                .issueDate(request.getIssueDate())
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : true)
                .user(user)
                .build();
        return toResponse(certificateRepository.save(cert));
    }

    @Transactional
    public String uploadFile(Long certId, MultipartFile file, String userEmail) {
        Certificate cert = getOwnedCertificate(certId, userEmail);
        validateFileType(file);

        // Delete old file if exists
        if (cert.getFileUrl() != null) {
            s3Service.deleteFile(cert.getFileUrl());
        }

        String url = s3Service.uploadFile(file, cert.getUser().getId());
        cert.setFileUrl(url);
        cert.setFileType(file.getContentType().startsWith("image") ? "IMAGE" : "PDF");
        certificateRepository.save(cert);
        return url;
    }

    public List<CertificateResponse> getMyCertificates(String userEmail) {
        User user = getUser(userEmail);
        return certificateRepository.findByUserId(user.getId())
                .stream().map(this::toResponse).toList();
    }

    public List<CertificateResponse> getPublicCertificates(Long userId) {
        return certificateRepository.findByUserIdAndIsPublicTrue(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public CertificateResponse update(Long certId, CertificateRequest request, String userEmail) {
        Certificate cert = getOwnedCertificate(certId, userEmail);
        if (request.getTitle() != null)
            cert.setTitle(request.getTitle());
        if (request.getDescription() != null)
            cert.setDescription(request.getDescription());
        if (request.getCategory() != null)
            cert.setCategory(request.getCategory());
        if (request.getIssuerName() != null)
            cert.setIssuerName(request.getIssuerName());
        if (request.getIssueDate() != null)
            cert.setIssueDate(request.getIssueDate());
        if (request.getIsPublic() != null)
            cert.setIsPublic(request.getIsPublic());
        return toResponse(certificateRepository.save(cert));
    }

    @Transactional
    public void togglePrivacy(Long certId, String userEmail) {
        Certificate cert = getOwnedCertificate(certId, userEmail);
        cert.setIsPublic(!cert.getIsPublic());
        certificateRepository.save(cert);
    }

    @Transactional
    public void delete(Long certId, String userEmail) {
        Certificate cert = getOwnedCertificate(certId, userEmail);
        if (cert.getFileUrl() != null)
            s3Service.deleteFile(cert.getFileUrl());
        certificateRepository.delete(cert);
    }

    // ---- helpers ----

    private Certificate getOwnedCertificate(Long certId, String userEmail) {
        Certificate cert = certificateRepository.findById(certId)
                .orElseThrow(() -> BusinessException.notFound("الشهادة غير موجودة"));
        if (!cert.getUser().getEmail().equals(userEmail)) {
            throw BusinessException.forbidden("لا تملكين صلاحية تعديل هذه الشهادة");
        }
        return cert;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> BusinessException.notFound("المستخدم غير موجود"));
    }

    private void validateFileType(MultipartFile file) {
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw BusinessException.badRequest("نوع الملف غير مدعوم. الأنواع المسموحة: JPEG, PNG, WebP, PDF");
        }
        if (file.getSize() > 20 * 1024 * 1024) {
            throw BusinessException.badRequest("حجم الملف يجب أن لا يتجاوز 20 ميجابايت");
        }
    }

    public CertificateResponse toResponse(Certificate cert) {
        double avg = cert.getEvaluations() == null ? 0.0
                : cert.getEvaluations().stream()
                        .mapToInt(e -> e.getRating()).average().orElse(0.0);
        return CertificateResponse.builder()
                .id(cert.getId())
                .title(cert.getTitle())
                .description(cert.getDescription())
                .category(cert.getCategory())
                .issuerName(cert.getIssuerName())
                .issueDate(cert.getIssueDate())
                .fileUrl(cert.getFileUrl())
                .fileType(cert.getFileType())
                .isPublic(cert.getIsPublic())
                .userId(cert.getUser().getId())
                .ownerName(cert.getUser().getName())
                .schoolName(cert.getUser().getSchoolName())
                .createdAt(cert.getCreatedAt())
                .averageRating(avg)
                .evaluationCount(cert.getEvaluations() == null ? 0 : cert.getEvaluations().size())
                .build();
    }
}
