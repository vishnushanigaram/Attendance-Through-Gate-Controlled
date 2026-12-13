package com.campus.attendance.repository;

import com.campus.attendance.entity.CampusLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface CampusLogRepository extends JpaRepository<CampusLog, Long> {

    Optional<CampusLog> findFirstByStudentIdAndExitTimeIsNullOrderByEntryTimeDesc(Long studentId);

    @Query(
        value = """
            SELECT cl FROM CampusLog cl
            JOIN FETCH cl.student s
            JOIN FETCH s.user u
            JOIN FETCH cl.entryAdmin
            LEFT JOIN FETCH cl.exitAdmin
            WHERE (:query IS NULL OR :query = ''
                   OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:startDateTime IS NULL OR cl.entryTime >= :startDateTime)
              AND (:endDateTime IS NULL OR cl.entryTime < :endDateTime)
              AND (:openOnly = false OR cl.exitTime IS NULL)
            ORDER BY cl.entryTime DESC
            """,
        countQuery = """
            SELECT COUNT(cl.id) FROM CampusLog cl
            JOIN cl.student s
            JOIN s.user u
            WHERE (:query IS NULL OR :query = ''
                   OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:startDateTime IS NULL OR cl.entryTime >= :startDateTime)
              AND (:endDateTime IS NULL OR cl.entryTime < :endDateTime)
              AND (:openOnly = false OR cl.exitTime IS NULL)
            """
    )
    Page<CampusLog> searchLogs(
        @Param("query") String query,
        @Param("startDateTime") LocalDateTime startDateTime,
        @Param("endDateTime") LocalDateTime endDateTime,
        @Param("openOnly") boolean openOnly,
        Pageable pageable
    );

    @Query(
        value = """
            SELECT cl FROM CampusLog cl
            JOIN FETCH cl.student s
            JOIN FETCH s.user
            JOIN FETCH cl.entryAdmin
            LEFT JOIN FETCH cl.exitAdmin
            WHERE UPPER(s.studentCode) = UPPER(:studentCode)
            ORDER BY cl.entryTime DESC
            """,
        countQuery = """
            SELECT COUNT(cl.id) FROM CampusLog cl
            JOIN cl.student s
            WHERE UPPER(s.studentCode) = UPPER(:studentCode)
            """
    )
    Page<CampusLog> findByStudentCodeOrderByEntryTimeDesc(
        @Param("studentCode") String studentCode,
        Pageable pageable
    );

    long countByEntryTimeBetween(LocalDateTime start, LocalDateTime end);

    long countByExitTimeBetween(LocalDateTime start, LocalDateTime end);

    @Query("""
        SELECT COUNT(cl) > 0 FROM CampusLog cl
        WHERE cl.student.id = :studentId
          AND cl.entryTime <= :timestamp
          AND (cl.exitTime IS NULL OR cl.exitTime >= :timestamp)
        """)
    boolean existsLogCoveringTimestamp(
        @Param("studentId") Long studentId,
        @Param("timestamp") LocalDateTime timestamp
    );
}
