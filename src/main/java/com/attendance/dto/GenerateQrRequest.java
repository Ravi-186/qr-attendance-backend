package com.attendance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GenerateQrRequest {
    @NotNull
    private Long subjectId;

    // optional, defaults to app.qr.default-validity-minutes
    private Integer validityMinutes;
}
