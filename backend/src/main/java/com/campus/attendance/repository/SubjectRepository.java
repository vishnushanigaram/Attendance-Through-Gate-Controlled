package com.campus.attendance.repository;

import com.campus.attendance.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    Optional<Subject> findBySubjectCodeIgnoreCase(String subjectCode);

    boolean existsBySubjectCodeIgnoreCase(String subjectCode);

    List<Subject> findBySchoolClassIdOrderBySubjectCodeAsc(Long classId);

    @Query("SELECT s FROM Subject s JOIN FETCH s.schoolClass ORDER BY s.subjectCode ASC")
    List<Subject> findAllWithClass();
}
