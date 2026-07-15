package com.attendance.service;

import com.attendance.dto.AttendanceRecordDto;
import com.attendance.dto.AttendanceSummaryDto;
import com.attendance.dto.ScanRequest;
import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceSession;
import com.attendance.entity.Subject;
import com.attendance.entity.User;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.AttendanceSessionRepository;
import com.attendance.repository.SubjectRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRepository attendanceRepository;
    private final SubjectRepository subjectRepository;

    @Transactional
    public String scanAndMark(User student, ScanRequest request) {
        AttendanceSession session = sessionRepository.findBySessionToken(request.getToken())
                .orElseThrow(() -> new EntityNotFoundException("Invalid or unrecognized QR code"));

        if (!session.isActive() || session.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("This QR code has expired. Ask your faculty to generate a new one.");
        }

        if (attendanceRepository.findBySessionAndStudent(session, student).isPresent()) {
            throw new IllegalStateException("You have already marked attendance for this session");
        }

        Attendance attendance = Attendance.builder()
                .session(session)
                .student(student)
                .markedAt(LocalDateTime.now())
                .status("PRESENT")
                .markedBy("SELF")
                .build();
        attendanceRepository.save(attendance);

        return "Attendance marked for " + session.getSubject().getName();
    }

    public List<AttendanceRecordDto> history(User student, Long subjectId) {
        List<Attendance> records = attendanceRepository.findByStudentAndSubject(student.getId(), subjectId);
        return records.stream().map(this::toRecordDto).toList();
    }

    public List<AttendanceSummaryDto> summary(User student) {
        List<Attendance> allRecords = attendanceRepository.findByStudentOrderByMarkedAtDesc(student);

        Map<Long, Long> attendedBySubject = allRecords.stream()
                .collect(Collectors.groupingBy(a -> a.getSession().getSubject().getId(), Collectors.counting()));

        List<Subject> subjects = subjectRepository.findAll();

        return subjects.stream().map(subject -> {
            long attended = attendedBySubject.getOrDefault(subject.getId(), 0L);
            // total sessions held for that subject (approximation: distinct sessions with at least one record,
            // plus this uses total sessions created for the subject as denominator)
            long totalSessions = sessionRepository.findAll().stream()
                    .filter(s -> s.getSubject().getId().equals(subject.getId()))
                    .count();
            double pct = totalSessions == 0 ? 0.0 : (attended * 100.0 / totalSessions);
            return AttendanceSummaryDto.builder()
                    .subjectId(subject.getId())
                    .subjectName(subject.getName())
                    .totalSessions(totalSessions)
                    .attendedSessions(attended)
                    .percentage(Math.round(pct * 100.0) / 100.0)
                    .build();
        }).filter(s -> s.getTotalSessions() > 0).toList();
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
