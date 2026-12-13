package com.campus.attendance.repository;

import com.campus.attendance.entity.Student;
import com.campus.attendance.enums.CampusStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserId(Long userId);

    Optional<Student> findByStudentCodeIgnoreCase(String studentCode);

    boolean existsByStudentCodeIgnoreCase(String studentCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Student s JOIN FETCH s.user WHERE UPPER(s.studentCode) = UPPER(:studentCode)")
    Optional<Student> findByStudentCodeForUpdate(@Param("studentCode") String studentCode);

    long countByCampusStatus(CampusStatus campusStatus);

    @Query(
        value = """
            SELECT DISTINCT s FROM Student s
            JOIN FETCH s.user u
            LEFT JOIN ClassStudent cs ON cs.student = s
            WHERE (:query IS NULL OR :query = ''
                   OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:campusStatus IS NULL OR s.campusStatus = :campusStatus)
              AND (:classId IS NULL OR cs.schoolClass.id = :classId)
              AND u.active = true
            """,
        countQuery = """
            SELECT COUNT(DISTINCT s.id) FROM Student s
            JOIN s.user u
            LEFT JOIN ClassStudent cs ON cs.student = s
            WHERE (:query IS NULL OR :query = ''
                   OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:campusStatus IS NULL OR s.campusStatus = :campusStatus)
              AND (:classId IS NULL OR cs.schoolClass.id = :classId)
              AND u.active = true
            """
    )
    Page<Student> searchStudents(
        @Param("query") String query,
        @Param("campusStatus") CampusStatus campusStatus,
        @Param("classId") Long classId,
        Pageable pageable
    );
}
