package com.athari.raqami.controller;

import com.athari.raqami.dto.certificate.*;
import com.athari.raqami.service.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    @GetMapping
    public ResponseEntity<List<CertificateResponse>> getMyCertificates(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(certificateService.getMyCertificates(user.getUsername()));
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<CertificateResponse>> getTeacherPublicCertificates(
            @PathVariable Long teacherId) {
        return ResponseEntity.ok(certificateService.getPublicCertificates(teacherId));
    }

    /** Serve file bytes directly from DB — no S3 needed */
    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) {
        byte[] data = certificateService.downloadFile(id);
        String type = certificateService.getFileType(id);
        MediaType mediaType = "IMAGE".equals(type) ? MediaType.IMAGE_JPEG : MediaType.APPLICATION_PDF;
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CACHE_CONTROL, "max-age=86400")
                .body(data);
    }

    @PostMapping
    public ResponseEntity<CertificateResponse> create(
            @Valid @RequestBody CertificateRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(certificateService.create(request, user.getUsername()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CertificateResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CertificateRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(certificateService.update(id, request, user.getUsername()));
    }

    @PostMapping("/{id}/upload")
    public ResponseEntity<String> uploadFile(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails user) {
        String url = certificateService.uploadFile(id, file, user.getUsername());
        return ResponseEntity.ok(url);
    }

    @PatchMapping("/{id}/privacy")
    public ResponseEntity<Void> togglePrivacy(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        certificateService.togglePrivacy(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        certificateService.delete(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }
}
