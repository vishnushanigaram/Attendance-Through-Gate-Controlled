package com.campus.attendance.repository;

import com.campus.attendance.entity.AttendanceSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {

    boolean existsBySchoolClassIdAndSubjectIdAndSessionDateAndSessionSlot(
        Long classId, Long subjectId, LocalDate sessionDate, Integer sessionSlot
    );

    @Query("""
        SELECT s FROM AttendanceSession s
        JOIN FETCH s.faculty f
        JOIN FETCH f.user
        JOIN FETCH s.schoolClass
        JOIN FETCH s.subject
        LEFT JOIN FETCH s.lastCorrectedBy
        WHERE s.id = :sessionId
        """)
    Optional<AttendanceSession> findByIdWithDetails(@Param("sessionId") Long sessionId);

    @Query(
        value = """
            SELECT s FROM AttendanceSession s
            JOIN FETCH s.faculty f
            JOIN FETCH f.user
            JOIN FETCH s.schoolClass
            JOIN FETCH s.subject
            WHERE (:facultyId IS NULL OR f.id = :facultyId)
              AND (:classId IS NULL OR s.schoolClass.id = :classId)
              AND (:subjectId IS NULL OR s.subject.id = :subjectId)
              AND (:fromDate IS NULL OR s.sessionDate >= :fromDate)
              AND (:toDate IS NULL OR s.sessionDate <= :toDate)
            ORDER BY s.sessionDate DESC, s.sessionSlot DESC, s.submittedAt DESC
            """,
        countQuery = """
            SELECT COUNT(s.id) FROM AttendanceSession s
            WHERE (:facultyId IS NULL OR s.faculty.id = :facultyId)
              AND (:classId IS NULL OR s.schoolClass.id = :classId)
              AND (:subjectId IS NULL OR s.subject.id = :subjectId)
              AND (:fromDate IS NULL OR s.sessionDate >= :fromDate)
              AND (:toDate IS NULL OR s.sessionDate <= :toDate)
            """
    )
    Page<AttendanceSession> searchSessions(
        @Param("facultyId") Long facultyId,
        @Param("classId") Long classId,
        @Param("subjectId") Long subjectId,
        @Param("fromDate") LocalDate fromDate,
        @Param("toDate") LocalDate toDate,
        Pageable pageable
    );

    long countBySessionDate(LocalDate sessionDate);

    List<AttendanceSession> findBySchoolClassId(Long classId);
}
