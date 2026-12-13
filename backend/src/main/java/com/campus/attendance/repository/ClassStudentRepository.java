package com.campus.attendance.repository;

import com.campus.attendance.entity.ClassStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClassStudentRepository extends JpaRepository<ClassStudent, Long> {

    @Query("""
        SELECT cs FROM ClassStudent cs
        JOIN FETCH cs.student s
        JOIN FETCH s.user u
        WHERE cs.schoolClass.id = :classId AND u.active = true
        ORDER BY s.studentCode ASC
        """)
    List<ClassStudent> findActiveByClassId(@Param("classId") Long classId);

    @Query("SELECT cs FROM ClassStudent cs JOIN FETCH cs.schoolClass WHERE cs.student.id = :studentId")
    List<ClassStudent> findByStudentIdWithClass(@Param("studentId") Long studentId);

    boolean existsBySchoolClassIdAndStudentId(Long classId, Long studentId);

    void deleteByStudentId(Long studentId);
}
