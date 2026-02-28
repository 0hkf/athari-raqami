package com.athari.raqami.dto.evaluation;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class EvaluationRequest {

    @NotNull(message = "معرف الشهادة مطلوب")
    private Long certificateId;

    @NotNull(message = "التقييم مطلوب")
    @Min(value = 1, message = "الحد الأدنى للتقييم هو 1")
    @Max(value = 5, message = "الحد الأقصى للتقييم هو 5")
    private Integer rating;

    @Size(max = 1000, message = "التعليق يجب أن لا يتجاوز 1000 حرف")
    private String comment;
}
