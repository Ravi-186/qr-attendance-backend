package com.attendance.controller;

import com.attendance.dto.ApiMessageResponse;
import com.attendance.dto.AttendanceRecordDto;
import com.attendance.dto.AttendanceSummaryDto;
import com.attendance.dto.ScanRequest;
import com.attendance.entity.User;
import com.attendance.security.CurrentUserProvider;
import com.attendance.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping("/attendance/scan")
    public ApiMessageResponse scan(Authentication authentication, @Valid @RequestBody ScanRequest request) {
        User student = currentUserProvider.get(authentication);
        String message = studentService.scanAndMark(student, request);
        return ApiMessageResponse.of(true, message);
    }

    @GetMapping("/attendance/history")
    public List<AttendanceRecordDto> history(Authentication authentication,
                                              @RequestParam(required = false) Long subjectId) {
        User student = currentUserProvider.get(authentication);
        return studentService.history(student, subjectId);
    }

    @GetMapping("/attendance/summary")
    public List<AttendanceSummaryDto> summary(Authentication authentication) {
        User student = currentUserProvider.get(authentication);
        return studentService.summary(student);
    }
}
