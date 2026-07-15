package com.attendance.service;

import com.attendance.dto.*;
import com.attendance.entity.Attendance;
import com.attendance.entity.Role;
import com.attendance.entity.Subject;
import com.attendance.entity.User;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.SubjectRepository;
import com.attendance.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final AttendanceRepository attendanceRepository;
    private final PasswordEncoder passwordEncoder;

    // ---------- Student management ----------

    @Transactional
    public UserDto createStudent(UserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        User student = User.builder()
                .name(dto.getName())
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(Role.STUDENT)
                .rollNumber(dto.getRollNumber())
                .department(dto.getDepartment())
                .active(true)
                .build();
        return toDto(userRepository.save(student));
    }

    public List<UserDto> listStudents() {
        return userRepository.findByRole(Role.STUDENT).stream().map(this::toDto).toList();
    }

    @Transactional
    public UserDto updateStudent(Long id, UserDto dto) {
        User student = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found"));
        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setRollNumber(dto.getRollNumber());
        student.setDepartment(dto.getDepartment());
        student.setActive(dto.isActive());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            student.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        return toDto(userRepository.save(student));
    }

    @Transactional
    public void deleteStudent(Long id) {
        userRepository.deleteById(id);
    }

    // ---------- Faculty management ----------

    @Transactional
    public UserDto createFaculty(UserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        User faculty = User.builder()
                .name(dto.getName())
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(Role.FACULTY)
                .department(dto.getDepartment())
                .active(true)
                .build();
        return toDto(userRepository.save(faculty));
    }

    public List<UserDto> listFaculty() {
        return userRepository.findByRole(Role.FACULTY).stream().map(this::toDto).toList();
    }

    // ---------- Subject management ----------

    @Transactional
    public SubjectDto createSubject(SubjectDto dto) {
        if (subjectRepository.existsByCode(dto.getCode())) {
            throw new IllegalArgumentException("Subject code already exists");
        }
        User faculty = userRepository.findById(dto.getFacultyId())
                .orElseThrow(() -> new EntityNotFoundException("Faculty not found"));

        Subject subject = Subject.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .semester(dto.getSemester())
                .faculty(faculty)
                .build();
        return toDto(subjectRepository.save(subject));
    }

    public List<SubjectDto> listSubjects() {
        return subjectRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public SubjectDto updateSubject(Long id, SubjectDto dto) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Subject not found"));
        subject.setName(dto.getName());
        subject.setSemester(dto.getSemester());
        if (dto.getFacultyId() != null) {
            User faculty = userRepository.findById(dto.getFacultyId())
                    .orElseThrow(() -> new EntityNotFoundException("Faculty not found"));
            subject.setFaculty(faculty);
        }
        return toDto(subjectRepository.save(subject));
    }

    @Transactional
    public void deleteSubject(Long id) {
        subjectRepository.deleteById(id);
    }

    // ---------- Reports ----------

    public List<AttendanceRecordDto> attendanceReport(Long subjectId, String fromDate, String toDate) {
        LocalDateTime from = (fromDate != null && !fromDate.isBlank())
                ? LocalDateTime.parse(fromDate + "T00:00:00") : null;
        LocalDateTime to = (toDate != null && !toDate.isBlank())
                ? LocalDateTime.parse(toDate + "T23:59:59") : null;

        List<Attendance> records = attendanceRepository.findBySubjectAndDateRange(subjectId, from, to);
        return records.stream().map(this::toRecordDto).toList();
    }

    // ---------- Mappers ----------

    private UserDto toDto(User u) {
        return UserDto.builder()
                .id(u.getId())
                .name(u.getName())
                .username(u.getUsername())
                .email(u.getEmail())
                .role(u.getRole().name())
                .rollNumber(u.getRollNumber())
                .department(u.getDepartment())
                .active(u.isActive())
                .build();
    }

    private SubjectDto toDto(Subject s) {
        return SubjectDto.builder()
                .id(s.getId())
                .name(s.getName())
                .code(s.getCode())
                .semester(s.getSemester())
                .facultyId(s.getFaculty() != null ? s.getFaculty().getId() : null)
                .facultyName(s.getFaculty() != null ? s.getFaculty().getName() : null)
                .build();
    }

    private AttendanceRecordDto toRecordDto(Attendance a) {
        return AttendanceRecordDto.builder()
                .attendanceId(a.getId())
                .sessionId(a.getSession().getId())
                .subjectName(a.getSession().getSubject().getName())
                .subjectCode(a.getSession().getSubject().getCode())
                .studentId(a.getStudent().getId())
                .studentName(a.getStudent().getName())
                .rollNumber(a.getStudent().getRollNumber())
                .markedAt(a.getMarkedAt())
                .status(a.getStatus())
                .markedBy(a.getMarkedBy())
                .build();
    }
}
