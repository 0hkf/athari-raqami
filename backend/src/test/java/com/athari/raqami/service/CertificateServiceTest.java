package com.athari.raqami.service;

import com.athari.raqami.dto.certificate.*;
import com.athari.raqami.entity.*;
import com.athari.raqami.exception.BusinessException;
import com.athari.raqami.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CertificateService - اختبارات خدمة الشهادات")
class CertificateServiceTest {

    @Mock
    CertificateRepository certificateRepository;
    @Mock
    UserRepository userRepository;

    @InjectMocks
    CertificateService certificateService;

    private User mockTeacher;
    private Certificate mockCert;

    @BeforeEach
    void setUp() {
        mockTeacher = User.builder()
                .id(1L).name("معلمة تجريبية")
                .email("teacher@school.moe.gov.sa")
                .role(Role.TEACHER).schoolName("مدرسة النور").build();

        mockCert = Certificate.builder()
                .id(10L).title("شهادة تميز").description("وصف")
                .category("تدريب").issuerName("وزارة التعليم")
                .isPublic(true).user(mockTeacher)
                .evaluations(new ArrayList<>()).build();
    }

    // ─── Create ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("إنشاء شهادة جديدة بنجاح")
    void create_withValidRequest_returnsCertificate() {
        CertificateRequest req = new CertificateRequest();
        req.setTitle("شهادة اكسل");
        req.setCategory("برنامج");
        req.setIsPublic(true);

        when(userRepository.findByEmail(mockTeacher.getEmail())).thenReturn(Optional.of(mockTeacher));
        when(certificateRepository.save(any())).thenReturn(mockCert);

        CertificateResponse response = certificateService.create(req, mockTeacher.getEmail());

        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("شهادة تميز");
        verify(certificateRepository).save(any(Certificate.class));
    }

    // ─── Get My Certificates ───────────────────────────────────────────────────

    @Test
    @DisplayName("استرجاع شهادات المعلمة")
    void getMyCertificates_returnsUserCertificates() {
        when(userRepository.findByEmail(mockTeacher.getEmail())).thenReturn(Optional.of(mockTeacher));
        when(certificateRepository.findByUserId(1L)).thenReturn(List.of(mockCert));

        List<CertificateResponse> certs = certificateService.getMyCertificates(mockTeacher.getEmail());

        assertThat(certs).hasSize(1);
        assertThat(certs.get(0).getIsPublic()).isTrue();
    }

    // ─── Upload File ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("رفع صورة وحفظها في قاعدة البيانات")
    void uploadFile_withImage_savesFileData() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "cert.jpg", "image/jpeg", "fake-image-bytes".getBytes());

        when(certificateRepository.findById(10L)).thenReturn(Optional.of(mockCert));
        when(certificateRepository.save(any())).thenReturn(mockCert);

        String url = certificateService.uploadFile(10L, file, mockTeacher.getEmail());

        assertThat(url).contains("/api/certificates/10/file");
        assertThat(mockCert.getFileType()).isEqualTo("IMAGE");
        verify(certificateRepository).save(mockCert);
    }

    @Test
    @DisplayName("رفع نوع ملف غير مدعوم يرجع خطأ")
    void uploadFile_withUnsupportedType_throwsException() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "virus.exe", "application/octet-stream", "data".getBytes());

        when(certificateRepository.findById(10L)).thenReturn(Optional.of(mockCert));

        assertThatThrownBy(() -> certificateService.uploadFile(10L, file, mockTeacher.getEmail()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("غير مدعوم");
    }

    // ─── Toggle Privacy ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("تغيير خصوصية الشهادة من عامة إلى خاصة")
    void togglePrivacy_flipsIsPublicFlag() {
        assertThat(mockCert.getIsPublic()).isTrue();
        when(certificateRepository.findById(10L)).thenReturn(Optional.of(mockCert));
        when(certificateRepository.save(any())).thenReturn(mockCert);

        certificateService.togglePrivacy(10L, mockTeacher.getEmail());

        assertThat(mockCert.getIsPublic()).isFalse();
    }

    // ─── Delete ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("حذف شهادة غير موجودة يرجع خطأ")
    void delete_withNonexistentId_throwsException() {
        when(certificateRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> certificateService.delete(999L, mockTeacher.getEmail()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("معلمة تحاول حذف شهادة شخص آخر يرجع خطأ")
    void delete_withWrongOwner_throwsForbidden() {
        when(certificateRepository.findById(10L)).thenReturn(Optional.of(mockCert));

        assertThatThrownBy(() -> certificateService.delete(10L, "other@school.moe.gov.sa"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("صلاحية");
    }
}
