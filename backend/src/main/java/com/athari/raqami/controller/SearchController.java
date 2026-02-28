package com.athari.raqami.controller;

import com.athari.raqami.dto.certificate.CertificateResponse;
import com.athari.raqami.dto.user.UserProfileResponse;
import com.athari.raqami.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/teachers")
    public ResponseEntity<List<UserProfileResponse>> searchTeachers(
            @RequestParam(defaultValue = "") String q) {
        return ResponseEntity.ok(searchService.searchTeachers(q));
    }

    @GetMapping("/schools")
    public ResponseEntity<List<String>> searchSchools(
            @RequestParam(defaultValue = "") String q) {
        return ResponseEntity.ok(searchService.searchSchools(q));
    }

    @GetMapping("/schools/{schoolName}/teachers")
    public ResponseEntity<List<UserProfileResponse>> getTeachersBySchool(
            @PathVariable String schoolName) {
        return ResponseEntity.ok(searchService.getTeachersBySchool(schoolName));
    }

    @GetMapping("/teachers/{teacherId}/certificates")
    public ResponseEntity<List<CertificateResponse>> getTeacherPublicCertificates(
            @PathVariable Long teacherId) {
        return ResponseEntity.ok(searchService.getPublicCertificatesByTeacher(teacherId));
    }
}
