package com.athari.raqami.service;

import com.athari.raqami.dto.certificate.CertificateResponse;
import com.athari.raqami.dto.user.UserProfileResponse;
import com.athari.raqami.entity.*;
import com.athari.raqami.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final UserRepository userRepository;
    private final CertificateRepository certificateRepository;
    private final CertificateService certificateService;

    public List<UserProfileResponse> searchTeachers(String query) {
        return userRepository.searchTeachers(query)
                .stream().map(this::toProfileResponse).toList();
    }

    public List<String> searchSchools(String query) {
        return userRepository.searchSchools(query);
    }

    public List<UserProfileResponse> getTeachersBySchool(String schoolName) {
        return userRepository.findBySchoolNameAndRole(schoolName, Role.TEACHER)
                .stream().map(this::toProfileResponse).toList();
    }

    public List<CertificateResponse> getPublicCertificatesByTeacher(Long teacherId) {
        return certificateRepository.findByUserIdAndIsPublicTrue(teacherId)
                .stream().map(certificateService::toResponse).toList();
    }

    private UserProfileResponse toProfileResponse(User u) {
        return UserProfileResponse.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .role(u.getRole().name())
                .schoolName(u.getSchoolName())
                .educationalStage(u.getEducationalStage())
                .avatarUrl(u.getAvatarUrl())
                .createdAt(u.getCreatedAt())
                .certificateCount(u.getCertificates() == null ? 0 : u.getCertificates().size())
                .build();
    }
}
