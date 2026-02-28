package com.athari.raqami.service;

import com.athari.raqami.dto.auth.*;
import com.athari.raqami.entity.User;
import com.athari.raqami.exception.BusinessException;
import com.athari.raqami.repository.UserRepository;
import com.athari.raqami.security.JwtUtil;
import com.athari.raqami.util.EmailValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final EmailValidator emailValidator;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Validate educational email
        if (!emailValidator.isValid(request.getEmail())) {
            throw BusinessException.badRequest(
                    "يجب استخدام البريد الإلكتروني الرسمي التعليمي (moe.gov.sa)");
        }

        // Check email uniqueness
        if (userRepository.existsByEmail(request.getEmail())) {
            throw BusinessException.conflict("البريد الإلكتروني مسجل مسبقاً");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail().toLowerCase().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .schoolName(request.getSchoolName())
                .educationalStage(request.getEducationalStage())
                .build();

        user = userRepository.save(user);

        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> BusinessException.notFound("المستخدم غير موجود"));

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .schoolName(user.getSchoolName())
                .build();
    }
}
