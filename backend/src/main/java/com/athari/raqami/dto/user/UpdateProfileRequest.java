package com.athari.raqami.dto.user;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    @Size(min = 2, max = 100, message = "الاسم يجب أن يكون بين 2 و 100 حرف")
    private String name;

    private String educationalStage;

    @Size(max = 200)
    private String schoolName;
}
