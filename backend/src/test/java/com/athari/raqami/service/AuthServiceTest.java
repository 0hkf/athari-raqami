package com.athari.raqami.service;

import com.athari.raqami.dto.auth.*;
import com.athari.raqami.entity.*;
import com.athari.raqami.exception.BusinessException;
import com.athari.raqami.repository.UserRepository;
import com.athari.raqami.security.JwtUtil;
import com.athari.raqami.util.EmailValidator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService - اختبارات خدمة المصادقة")
class AuthServiceTest {

    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    JwtUtil jwtUtil;
    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    EmailValidator emailValidator;

    @InjectMocks
    AuthService authService;

    // ─── Register ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("تسجيل معلمة جديدة بنجاح")
    void register_withValidTeacher_returnsTokens() {
        // Given
        RegisterRequest req = new RegisterRequest();
        req.setName("سارة الأحمدي");
        req.setEmail("t123@school.moe.gov.sa");
        req.setPassword("Secure@1234");
        req.setRole(Role.TEACHER);
        req.setSchoolName("مدرسة النور");
        req.setEducationalStage("ابتدائي");

        when(emailValidator.isValid(req.getEmail())).thenReturn(true);
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(req.getPassword())).thenReturn("hashed_password");

        User savedUser = User.builder()
                .id(1L).name(req.getName()).email(req.getEmail())
                .role(Role.TEACHER).schoolName(req.getSchoolName()).build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtUtil.generateAccessToken(anyString(), anyString())).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(anyString())).thenReturn("refresh_token");

        // When
        AuthResponse response = authService.register(req);

        // Then
        assertThat(response.getAccessToken()).isEqualTo("access_token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh_token");
        assertThat(response.getName()).isEqualTo("سارة الأحمدي");
        assertThat(response.getRole()).isEqualTo(Role.TEACHER);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("تسجيل بإيميل غير صالح يرجع خطأ")
    void register_withInvalidEmail_throwsException() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("invalid@gmail.com");
        req.setPassword("Secure@1234");

        when(emailValidator.isValid(req.getEmail())).thenReturn(false);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("البريد الإلكتروني");
    }

    @Test
    @DisplayName("تسجيل بإيميل موجود مسبقاً يرجع خطأ")
    void register_withDuplicateEmail_throwsException() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("existing@school.moe.gov.sa");
        req.setPassword("Secure@1234");

        when(emailValidator.isValid(req.getEmail())).thenReturn(true);
        when(userRepository.existsByEmail(req.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("مسجل");
    }

    // ─── Login ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("تسجيل دخول صحيح يرجع التوكن")
    void login_withCorrectCredentials_returnsTokens() {
        LoginRequest req = new LoginRequest();
        req.setEmail("t123@school.moe.gov.sa");
        req.setPassword("Secure@1234");

        User user = User.builder()
                .id(1L).name("سارة").email(req.getEmail())
                .role(Role.TEACHER).schoolName("النور").build();

        when(userRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(user));
        when(jwtUtil.generateAccessToken(anyString(), anyString())).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(anyString())).thenReturn("refresh_token");

        AuthResponse response = authService.login(req);

        assertThat(response.getAccessToken()).isNotBlank();
        assertThat(response.getEmail()).isEqualTo(req.getEmail());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("تسجيل دخول بمستخدم غير موجود يرجع خطأ")
    void login_withUnknownEmail_throwsException() {
        LoginRequest req = new LoginRequest();
        req.setEmail("nobody@school.moe.gov.sa");
        req.setPassword("wrong");

        when(userRepository.findByEmail(req.getEmail())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(BusinessException.class);
    }
}
