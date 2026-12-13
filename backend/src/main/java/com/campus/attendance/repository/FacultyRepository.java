package com.campus.attendance.repository;

import com.campus.attendance.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    Optional<Faculty> findByUserId(Long userId);

    Optional<Faculty> findByFacultyCodeIgnoreCase(String facultyCode);

    boolean existsByFacultyCodeIgnoreCase(String facultyCode);

    @Query("SELECT f FROM Faculty f JOIN FETCH f.user u WHERE u.active = true ORDER BY f.facultyCode ASC")
    List<Faculty> findAllActiveWithUser();
}
