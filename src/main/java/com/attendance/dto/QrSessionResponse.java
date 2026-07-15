package com.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrSessionResponse {
    private Long sessionId;
    private String subjectName;
    private String qrImageBase64; // data:image/png;base64,...
    private String sessionToken;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private boolean active;
    private long presentCount;
}
