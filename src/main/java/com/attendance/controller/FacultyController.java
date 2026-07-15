package com.attendance.controller;

import com.attendance.dto.*;
import com.attendance.entity.User;
import com.attendance.security.CurrentUserProvider;
import com.attendance.service.FacultyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
@RequiredArgsConstructor
public class FacultyController {

    private final FacultyService facultyService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/subjects")
    public List<SubjectDto> mySubjects(Authentication authentication) {
        User faculty = currentUserProvider.get(authentication);
        return facultyService.mySubjects(faculty);
    }

    @GetMapping("/students")
    public List<UserDto> listStudents() {
        return facultyService.listStudents();
    }

    @PostMapping("/qr/generate")
    public QrSessionResponse generateQr(Authentication authentication, @Valid @RequestBody GenerateQrRequest request) {
        User faculty = currentUserProvider.get(authentication);
        return facultyService.generateQr(faculty, request);
    }

    @GetMapping("/qr/session/{sessionId}/status")
    public QrSessionResponse sessionStatus(Authentication authentication, @PathVariable Long sessionId) {
        User faculty = currentUserProvider.get(authentication);
        return facultyService.getSessionStatus(faculty, sessionId);
    }

    @PostMapping("/attendance/manual")
    public ApiMessageResponse markManually(Authentication authentication, @Valid @RequestBody ManualAttendanceRequest request) {
        User faculty = currentUserProvider.get(authentication);
        return facultyService.markManually(faculty, request);
    }

    @GetMapping("/attendance")
    public List<AttendanceRecordDto> viewAttendance(Authentication authentication,
                                                      @RequestParam Long subjectId,
                                                      @RequestParam(required = false) String from,
                                                      @RequestParam(required = false) String to) {
        User faculty = currentUserProvider.get(authentication);
        return facultyService.viewAttendance(faculty, subjectId, from, to);
    }
}
