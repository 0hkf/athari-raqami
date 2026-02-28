package com.athari.raqami.dto.evaluation;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationResponse {
    private Long id;
    private Integer rating;
    private String comment;
    private Long certificateId;
    private String certificateTitle;
    private Long principalId;
    private String principalName;
    private LocalDateTime createdAt;
}
