package com.athari.raqami.dto.user;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Long id;
    private String name;
    private String email;
    private String role;
    private String schoolName;
    private String educationalStage;
    private String avatarUrl;
    private LocalDateTime createdAt;
    private int certificateCount;
}
