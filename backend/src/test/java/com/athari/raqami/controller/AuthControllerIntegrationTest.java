package com.athari.raqami.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
@DisplayName("Auth API - اختبارات تكاملية")
class AuthControllerIntegrationTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;

    // ─── Register ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/auth/register - تسجيل معلمة جديدة بنجاح")
    void register_teacher_returns201() throws Exception {
        var body = Map.of(
                "name", "منى العتيبي",
                "email", "mona.test@school.moe.gov.sa",
                "password", "Test@12345",
                "role", "TEACHER",
                "schoolName", "مدرسة الأمل",
                "educationalStage", "متوسط");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andExpect(jsonPath("$.name").value("منى العتيبي"));
    }

    @Test
    @DisplayName("POST /api/auth/register - إيميل غير تعليمي يرجع 400")
    void register_invalidEmail_returns400() throws Exception {
        var body = Map.of(
                "name", "فاطمة",
                "email", "fatima@gmail.com",
                "password", "Test@12345",
                "role", "TEACHER",
                "schoolName", "مدرسة");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/auth/register - تكرار الإيميل يرجع 409")
    void register_duplicateEmail_returns409() throws Exception {
        var body = Map.of(
                "name", "هند",
                "email", "hind.dup@school.moe.gov.sa",
                "password", "Test@12345",
                "role", "TEACHER",
                "schoolName", "مدرسة الأمل",
                "educationalStage", "ابتدائي");
        String json = objectMapper.writeValueAsString(body);

        // Register once
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());

        // Register again with same email → 409
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    // ─── Login ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/auth/login - دخول صحيح يرجع توكن")
    void login_validCredentials_returns200() throws Exception {
        // Register first
        String email = "login.test@school.moe.gov.sa";
        String password = "Login@12345";
        var regBody = Map.of("name", "نورة", "email", email, "password", password,
                "role", "TEACHER", "schoolName", "مدرسة", "educationalStage", "ثانوي");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(regBody)));

        // Login
        var loginBody = Map.of("email", email, "password", password);
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    @DisplayName("POST /api/auth/login - كلمة مرور خاطئة يرجع 401")
    void login_wrongPassword_returns401() throws Exception {
        var body = Map.of(
                "email", "nobody@school.moe.gov.sa",
                "password", "WrongPassword!");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());
    }
}
