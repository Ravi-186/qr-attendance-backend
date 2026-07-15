package com.attendance.repository;

import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceSession;
import com.attendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findBySession(AttendanceSession session);

    Optional<Attendance> findBySessionAndStudent(AttendanceSession session, User student);

    List<Attendance> findByStudentOrderByMarkedAtDesc(User student);

    @Query("select a from Attendance a where a.session.subject.id = :subjectId " +
           "and (:from is null or a.markedAt >= :from) and (:to is null or a.markedAt <= :to) " +
           "order by a.markedAt desc")
    List<Attendance> findBySubjectAndDateRange(@Param("subjectId") Long subjectId,
                                                @Param("from") LocalDateTime from,
                                                @Param("to") LocalDateTime to);

    @Query("select a from Attendance a where a.student.id = :studentId " +
           "and (:subjectId is null or a.session.subject.id = :subjectId) " +
           "order by a.markedAt desc")
    List<Attendance> findByStudentAndSubject(@Param("studentId") Long studentId,
                                              @Param("subjectId") Long subjectId);

    long countBySession(AttendanceSession session);
}
