package com.athari.raqami.dto.auth;

import com.athari.raqami.entity.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "الاسم مطلوب")
    @Size(min = 2, max = 100, message = "الاسم يجب أن يكون بين 2 و 100 حرف")
    private String name;

    @NotBlank(message = "البريد الإلكتروني مطلوب")
    @Email(message = "صيغة البريد الإلكتروني غير صحيحة")
    private String email;

    @NotBlank(message = "كلمة المرور مطلوبة")
    @Size(min = 8, message = "كلمة المرور يجب أن تكون 8 أحرف على الأقل")
    private String password;

    @NotNull(message = "الدور مطلوب")
    private Role role;

    @NotBlank(message = "اسم المدرسة مطلوب")
    private String schoolName;

    private String educationalStage;
}
