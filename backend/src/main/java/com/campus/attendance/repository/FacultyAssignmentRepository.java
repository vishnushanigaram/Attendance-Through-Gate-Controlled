package com.campus.attendance.repository;

import com.campus.attendance.entity.FacultyAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FacultyAssignmentRepository extends JpaRepository<FacultyAssignment, Long> {

    @Query("""
        SELECT fa FROM FacultyAssignment fa
        JOIN FETCH fa.faculty f
        JOIN FETCH f.user
        JOIN FETCH fa.schoolClass
        JOIN FETCH fa.subject
        WHERE fa.faculty.id = :facultyId
        ORDER BY fa.schoolClass.classCode ASC, fa.subject.subjectCode ASC
        """)
    List<FacultyAssignment> findByFacultyIdWithDetails(@Param("facultyId") Long facultyId);

    @Query("""
        SELECT fa FROM FacultyAssignment fa
        JOIN FETCH fa.faculty f
        JOIN FETCH f.user
        JOIN FETCH fa.schoolClass
        JOIN FETCH fa.subject
        ORDER BY fa.schoolClass.classCode ASC, fa.subject.subjectCode ASC
        """)
    List<FacultyAssignment> findAllWithDetails();

    boolean existsByFacultyIdAndSchoolClassId(Long facultyId, Long classId);

    boolean existsByFacultyIdAndSchoolClassIdAndSubjectId(Long facultyId, Long classId, Long subjectId);
}
