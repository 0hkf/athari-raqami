package com.athari.raqami.controller;

import com.athari.raqami.dto.evaluation.*;
import com.athari.raqami.service.EvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping
    public ResponseEntity<EvaluationResponse> addEvaluation(
            @Valid @RequestBody EvaluationRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evaluationService.addEvaluation(request, user.getUsername()));
    }

    @GetMapping("/certificate/{certId}")
    public ResponseEntity<List<EvaluationResponse>> getCertificateEvaluations(
            @PathVariable Long certId) {
        return ResponseEntity.ok(evaluationService.getCertificateEvaluations(certId));
    }

    @PutMapping("/{evalId}")
    public ResponseEntity<EvaluationResponse> updateEvaluation(
            @PathVariable Long evalId,
            @Valid @RequestBody EvaluationRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(evaluationService.updateEvaluation(evalId, request, user.getUsername()));
    }
}
