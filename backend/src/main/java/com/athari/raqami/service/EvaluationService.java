package com.athari.raqami.service;

import com.athari.raqami.dto.evaluation.*;
import com.athari.raqami.entity.*;
import com.athari.raqami.exception.BusinessException;
import com.athari.raqami.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public EvaluationResponse addEvaluation(EvaluationRequest request, String principalEmail) {
        User principal = userRepository.findByEmail(principalEmail)
                .orElseThrow(() -> BusinessException.notFound("المستخدم غير موجود"));

        Certificate cert = certificateRepository.findById(request.getCertificateId())
                .orElseThrow(() -> BusinessException.notFound("الشهادة غير موجودة"));

        // Verify same school
        if (!cert.getUser().getSchoolName().equalsIgnoreCase(principal.getSchoolName())) {
            throw BusinessException.forbidden("لا يمكنك تقييم شهادة معلمة من مدرسة مختلفة");
        }

        // Prevent duplicate evaluation from same principal
        if (evaluationRepository.existsByCertificateIdAndPrincipalId(cert.getId(), principal.getId())) {
            throw BusinessException.conflict("لقد قمتِ بتقييم هذه الشهادة مسبقاً");
        }

        Evaluation evaluation = Evaluation.builder()
                .rating(request.getRating())
                .comment(request.getComment())
                .certificate(cert)
                .principal(principal)
                .build();

        evaluation = evaluationRepository.save(evaluation);

        // Notify the teacher
        notificationService.createNotification(
                cert.getUser(),
                "قامت المديرة " + principal.getName() + " بتقييم شهادتك: " + cert.getTitle(),
                cert.getId());

        return toResponse(evaluation);
    }

    public List<EvaluationResponse> getCertificateEvaluations(Long certId) {
        return evaluationRepository.findByCertificateId(certId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public EvaluationResponse updateEvaluation(Long evalId, EvaluationRequest request, String principalEmail) {
        Evaluation eval = evaluationRepository.findById(evalId)
                .orElseThrow(() -> BusinessException.notFound("التقييم غير موجود"));

        if (!eval.getPrincipal().getEmail().equals(principalEmail)) {
            throw BusinessException.forbidden("لا تملكين صلاحية تعديل هذا التقييم");
        }
        eval.setRating(request.getRating());
        if (request.getComment() != null)
            eval.setComment(request.getComment());
        return toResponse(evaluationRepository.save(eval));
    }

    private EvaluationResponse toResponse(Evaluation e) {
        return EvaluationResponse.builder()
                .id(e.getId())
                .rating(e.getRating())
                .comment(e.getComment())
                .certificateId(e.getCertificate().getId())
                .certificateTitle(e.getCertificate().getTitle())
                .principalId(e.getPrincipal().getId())
                .principalName(e.getPrincipal().getName())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
