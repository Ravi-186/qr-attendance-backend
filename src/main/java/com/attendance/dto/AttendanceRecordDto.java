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
public class AttendanceRecordDto {
    private Long attendanceId;
    private Long sessionId;
    private String subjectName;
    private String subjectCode;
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private LocalDateTime markedAt;
    private String status;
    private String markedBy;
}
