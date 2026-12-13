package com.campus.attendance.service;

import com.campus.attendance.dto.academic.*;

import java.util.List;

public interface AcademicService {
    List<FacultyResponse> getAllFaculty();
    FacultyResponse createFaculty(FacultyRequest request);

    List<ClassResponse> getAllClasses();
    ClassResponse createClass(ClassRequest request);
    void enrollStudentInClass(Long classId, Long studentId);

    List<SubjectResponse> getSubjects(Long classId);
    SubjectResponse createSubject(SubjectRequest request);

    List<AssignmentResponse> getAllAssignments();
    AssignmentResponse createAssignment(AssignmentRequest request);
}
