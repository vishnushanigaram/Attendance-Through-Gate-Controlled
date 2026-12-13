package com.campus.attendance.service;

import com.campus.attendance.dto.academic.AssignmentResponse;
import com.campus.attendance.dto.attendance.AttendanceCorrectionRequest;
import com.campus.attendance.dto.attendance.AttendanceSessionCreateRequest;
import com.campus.attendance.dto.attendance.AttendanceSessionResponse;
import com.campus.attendance.dto.attendance.ClassStudentEligibilityDto;
import com.campus.attendance.dto.common.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    List<AssignmentResponse> getAssignedClasses(String facultyUsername);
    List<ClassStudentEligibilityDto> getClassStudentsWithEligibility(Long classId, String facultyUsername);
    AttendanceSessionResponse submitAttendanceSession(AttendanceSessionCreateRequest request, String facultyUsername);
    AttendanceSessionResponse correctAttendanceSession(Long sessionId, AttendanceCorrectionRequest request, String username);
    PagedResponse<AttendanceSessionResponse> getSessions(
        String username, Long classId, Long subjectId, LocalDate fromDate, LocalDate toDate, Pageable pageable
    );
    AttendanceSessionResponse getSessionById(Long sessionId, String username);
}
