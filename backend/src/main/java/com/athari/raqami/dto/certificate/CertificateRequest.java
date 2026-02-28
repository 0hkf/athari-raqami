package com.athari.raqami.dto.certificate;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CertificateRequest {

    @NotBlank(message = "عنوان الشهادة مطلوب")
    @Size(max = 200, message = "العنوان يجب أن لا يتجاوز 200 حرف")
    private String title;

    private String description;

    private String category;

    private String issuerName;

    private String issueDate;

    private Boolean isPublic = true;
}
