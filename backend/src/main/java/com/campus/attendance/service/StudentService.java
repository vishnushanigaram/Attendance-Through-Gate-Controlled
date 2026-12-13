package com.campus.attendance.service;

import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.dto.student.StudentRequest;
import com.campus.attendance.dto.student.StudentResponse;
import com.campus.attendance.enums.CampusStatus;
import org.springframework.data.domain.Pageable;

public interface StudentService {
    PagedResponse<StudentResponse> getStudents(String query, CampusStatus campusStatus, Long classId, Pageable pageable);
    StudentResponse getStudentById(Long id);
    StudentResponse createStudent(StudentRequest request);
    StudentResponse updateStudent(Long id, StudentRequest request);
    void deleteStudent(Long id);
}
