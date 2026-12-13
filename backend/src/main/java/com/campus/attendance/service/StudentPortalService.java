package com.campus.attendance.service;

import com.campus.attendance.dto.attendance.AttendanceRecordResponse;
import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.dto.report.StudentDashboardResponse;
import com.campus.attendance.dto.report.SubjectAttendanceSummaryDto;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface StudentPortalService {
    StudentDashboardResponse getMyDashboard(String username);
    StudentDashboardResponse getDashboardForStudentId(Long studentId);
    PagedResponse<AttendanceRecordResponse> getMyAttendanceHistory(
        String username, Long subjectId, LocalDate fromDate, LocalDate toDate, Pageable pageable
    );
    List<SubjectAttendanceSummaryDto> getMySubjectSummary(String username);
}
