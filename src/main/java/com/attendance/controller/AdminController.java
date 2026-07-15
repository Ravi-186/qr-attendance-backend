package com.attendance.controller;

import com.attendance.dto.AttendanceRecordDto;
import com.attendance.dto.SubjectDto;
import com.attendance.dto.UserDto;
import com.attendance.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ---- Students ----
    @PostMapping("/students")
    public UserDto createStudent(@Valid @RequestBody UserDto dto) {
        return adminService.createStudent(dto);
    }

    @GetMapping("/students")
    public List<UserDto> listStudents() {
        return adminService.listStudents();
    }

    @PutMapping("/students/{id}")
    public UserDto updateStudent(@PathVariable Long id, @RequestBody UserDto dto) {
        return adminService.updateStudent(id, dto);
    }

    @DeleteMapping("/students/{id}")
    public void deleteStudent(@PathVariable Long id) {
        adminService.deleteStudent(id);
    }

    // ---- Faculty ----
    @PostMapping("/faculty")
    public UserDto createFaculty(@Valid @RequestBody UserDto dto) {
        return adminService.createFaculty(dto);
    }

    @GetMapping("/faculty")
    public List<UserDto> listFaculty() {
        return adminService.listFaculty();
    }

    // ---- Subjects ----
    @PostMapping("/subjects")
    public SubjectDto createSubject(@Valid @RequestBody SubjectDto dto) {
        return adminService.createSubject(dto);
    }

    @GetMapping("/subjects")
    public List<SubjectDto> listSubjects() {
        return adminService.listSubjects();
    }

    @PutMapping("/subjects/{id}")
    public SubjectDto updateSubject(@PathVariable Long id, @RequestBody SubjectDto dto) {
        return adminService.updateSubject(id, dto);
    }

    @DeleteMapping("/subjects/{id}")
    public void deleteSubject(@PathVariable Long id) {
        adminService.deleteSubject(id);
    }

    // ---- Reports ----
    @GetMapping("/reports")
    public List<AttendanceRecordDto> report(@RequestParam Long subjectId,
                                             @RequestParam(required = false) String from,
                                             @RequestParam(required = false) String to) {
        return adminService.attendanceReport(subjectId, from, to);
    }
}
