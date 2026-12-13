package com.campus.attendance.repository;

import com.campus.attendance.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {
    Optional<SchoolClass> findByClassCodeIgnoreCase(String classCode);
    boolean existsByClassCodeIgnoreCase(String classCode);
}
