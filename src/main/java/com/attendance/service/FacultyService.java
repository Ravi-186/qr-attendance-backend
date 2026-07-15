package com.attendance.service;

import com.attendance.dto.*;
import com.attendance.entity.*;
import com.attendance.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FacultyService {

    private final SubjectRepository subjectRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final QrCodeService qrCodeService;

    @Value("${app.qr.default-validity-minutes}")
    private int defaultValidityMinutes;

    public List<SubjectDto> mySubjects(User faculty) {
        return subjectRepository.findByFaculty(faculty).stream().map(this::toDto).toList();
    }

    public List<UserDto> listStudents() {
        return userRepository.findByRole(Role.STUDENT).stream().map(this::toUserDto).toList();
    }

    @Transactional
    public QrSessionResponse generateQr(User faculty, GenerateQrRequest request) {
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new EntityNotFoundException("Subject not found"));

        if (subject.getFaculty() == null || !subject.getFaculty().getId().equals(faculty.getId())) {
            throw new IllegalArgumentException("You are not assigned to this subject");
        }

        int validity = (request.getValidityMinutes() != null && request.getValidityMinutes() > 0)
                ? request.getValidityMinutes() : defaultValidityMinutes;

        LocalDateTime now = LocalDateTime.now();
        String token = UUID.randomUUID().toString();

        AttendanceSession session = AttendanceSession.builder()
                .subject(subject)
                .faculty(faculty)
                .sessionToken(token)
                .createdAt(now)
                .expiresAt(now.plusMinutes(validity))
                .active(true)
                .build();
        session = sessionRepository.save(session);

        return toQrResponse(session);
    }

    public QrSessionResponse getSessionStatus(User faculty, Long sessionId) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Session not found"));
        if (!session.getFaculty().getId().equals(faculty.getId())) {
            throw new IllegalArgumentException("Not your session");
        }
        return toQrResponse(session);
    }

    @Transactional
    public ApiMessageResponse markManually(User faculty, ManualAttendanceRequest request) {
        AttendanceSession session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new EntityNotFoundException("Session not found"));
        if (!session.getFaculty().getId().equals(faculty.getId())) {
            throw new IllegalArgumentException("Not your session");
        }
        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new EntityNotFoundException("Student not found"));

        if (attendanceRepository.findBySessionAndStudent(session, student).isPresent()) {
            return ApiMessageResponse.of(false, "Attendance already marked for this student");
        }

        Attendance attendance = Attendance.builder()
                .session(session)
                .student(student)
                .markedAt(LocalDateTime.now())
                .status("PRESENT")
                .markedBy("FACULTY")
                .build();
        attendanceRepository.save(attendance);
        return ApiMessageResponse.of(true, "Attendance marked for " + student.getName());
    }

    public List<AttendanceRecordDto> viewAttendance(User faculty, Long subjectId, String fromDate, String toDate) {
        LocalDateTime from = (fromDate != null && !fromDate.isBlank())
                ? LocalDateTime.parse(fromDate + "T00:00:00") : null;
        LocalDateTime to = (toDate != null && !toDate.isBlank())
                ? LocalDateTime.parse(toDate + "T23:59:59") : null;

        List<Attendance> records = attendanceRepository.findBySubjectAndDateRange(subjectId, from, to);
        // ensure the subject actually belongs to this faculty
        records = records.stream()
                .filter(a -> a.getSession().getFaculty().getId().equals(faculty.getId()))
                .toList();
        return records.stream().map(this::toRecordDto).toList();
    }

    // ---------- Mappers ----------

    private UserDto toUserDto(User u) {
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

    private QrSessionResponse toQrResponse(AttendanceSession session) {
        boolean stillActive = session.isActive() && session.getExpiresAt().isAfter(LocalDateTime.now());
        long presentCount = attendanceRepository.countBySession(session);
        return QrSessionResponse.builder()
                .sessionId(session.getId())
                .subjectName(session.getSubject().getName())
                .qrImageBase64(qrCodeService.generateQrBase64(session.getSessionToken()))
                .sessionToken(session.getSessionToken())
                .createdAt(session.getCreatedAt())
                .expiresAt(session.getExpiresAt())
                .active(stillActive)
                .presentCount(presentCount)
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
