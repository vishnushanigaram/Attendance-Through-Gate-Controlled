package com.campus.attendance.repository;

import com.campus.attendance.entity.AttendanceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    @Query("""
        SELECT r FROM AttendanceRecord r
        JOIN FETCH r.student s
        JOIN FETCH s.user
        WHERE r.session.id = :sessionId
        ORDER BY s.studentCode ASC
        """)
    List<AttendanceRecord> findBySessionIdWithStudent(@Param("sessionId") Long sessionId);

    @Query("""
        SELECT r FROM AttendanceRecord r
        JOIN FETCH r.session sess
        JOIN FETCH sess.schoolClass
        JOIN FETCH sess.subject
        JOIN FETCH sess.faculty f
        JOIN FETCH f.user
        WHERE r.student.id = :studentId
        ORDER BY sess.sessionDate DESC, sess.sessionSlot DESC, sess.submittedAt DESC
        """)
    List<AttendanceRecord> findAllByStudentIdWithSession(@Param("studentId") Long studentId);

    @Query(
        value = """
            SELECT r FROM AttendanceRecord r
            JOIN FETCH r.session sess
            JOIN FETCH sess.schoolClass
            JOIN FETCH sess.subject
            JOIN FETCH sess.faculty f
            JOIN FETCH f.user
            WHERE r.student.id = :studentId
              AND (:subjectId IS NULL OR sess.subject.id = :subjectId)
              AND (:fromDate IS NULL OR sess.sessionDate >= :fromDate)
              AND (:toDate IS NULL OR sess.sessionDate <= :toDate)
            ORDER BY sess.sessionDate DESC, sess.sessionSlot DESC, sess.submittedAt DESC
            """,
        countQuery = """
            SELECT COUNT(r.id) FROM AttendanceRecord r
            JOIN r.session sess
            WHERE r.student.id = :studentId
              AND (:subjectId IS NULL OR sess.subject.id = :subjectId)
              AND (:fromDate IS NULL OR sess.sessionDate >= :fromDate)
              AND (:toDate IS NULL OR sess.sessionDate <= :toDate)
            """
    )
    Page<AttendanceRecord> searchStudentRecords(
        @Param("studentId") Long studentId,
        @Param("subjectId") Long subjectId,
        @Param("fromDate") LocalDate fromDate,
        @Param("toDate") LocalDate toDate,
        Pageable pageable
    );

    @Query("""
        SELECT r FROM AttendanceRecord r
        JOIN FETCH r.session sess
        JOIN FETCH r.student s
        JOIN FETCH s.user
        WHERE sess.schoolClass.id = :classId
        """)
    List<AttendanceRecord> findAllByClassIdWithDetails(@Param("classId") Long classId);
}
