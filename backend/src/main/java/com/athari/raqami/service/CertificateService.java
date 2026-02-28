package com.athari.raqami.service;

import com.athari.raqami.dto.certificate.*;
import com.athari.raqami.entity.*;
import com.athari.raqami.exception.BusinessException;
import com.athari.raqami.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;

    private static final List<String> ALLOWED_TYPES = List.of(
            "image/jpeg", "image/png", "image/webp", "application/pdf");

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
        try {
            cert.setFileData(file.getBytes());
            cert.setFileName(file.getOriginalFilename());
            cert.setFileType(file.getContentType().startsWith("image") ? "IMAGE" : "PDF");
            certificateRepository.save(cert);
            return "/api/certificates/" + certId + "/file";
        } catch (IOException e) {
            throw BusinessException.badRequest("فشل في رفع الملف");
        }
    }

    public byte[] downloadFile(Long certId) {
        Certificate cert = certificateRepository.findById(certId)
                .orElseThrow(() -> BusinessException.notFound("الشهادة غير موجودة"));
        if (cert.getFileData() == null) {
            throw BusinessException.notFound("لا يوجد ملف مرفق لهذه الشهادة");
        }
        return cert.getFileData();
    }

    public String getFileType(Long certId) {
        return certificateRepository.findById(certId)
                .map(Certificate::getFileType)
                .orElseThrow(() -> BusinessException.notFound("الشهادة غير موجودة"));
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
            throw BusinessException.badRequest("حجم الملف يجب ألا يتجاوز 20 ميجابايت");
        }
    }

    public CertificateResponse toResponse(Certificate cert) {
        double avg = cert.getEvaluations() == null ? 0.0
                : cert.getEvaluations().stream()
                        .mapToInt(e -> e.getRating()).average().orElse(0.0);

        String fileUrl = cert.getFileData() != null
                ? "/api/certificates/" + cert.getId() + "/file"
                : null;

        return CertificateResponse.builder()
                .id(cert.getId())
                .title(cert.getTitle())
                .description(cert.getDescription())
                .category(cert.getCategory())
                .issuerName(cert.getIssuerName())
                .issueDate(cert.getIssueDate())
                .fileUrl(fileUrl)
                .fileType(cert.getFileType())
                .fileName(cert.getFileName())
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
