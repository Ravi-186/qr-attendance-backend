package com.attendance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ManualAttendanceRequest {
    @NotNull
    private Long sessionId;

    @NotNull
    private Long studentId;
}
