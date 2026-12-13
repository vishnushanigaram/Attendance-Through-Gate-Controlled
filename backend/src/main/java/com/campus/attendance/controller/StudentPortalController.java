package com.campus.attendance.controller;

import com.campus.attendance.dto.attendance.AttendanceRecordResponse;
import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.dto.report.StudentDashboardResponse;
import com.campus.attendance.dto.report.SubjectAttendanceSummaryDto;
import com.campus.attendance.service.StudentPortalService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentPortalController {

    private final StudentPortalService studentPortalService;

    public StudentPortalController(StudentPortalService studentPortalService) {
        this.studentPortalService = studentPortalService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<StudentDashboardResponse> getDashboard(Authentication authentication) {
        return ResponseEntity.ok(studentPortalService.getMyDashboard(authentication.getName()));
    }

    @GetMapping("/attendance")
    public ResponseEntity<PagedResponse<AttendanceRecordResponse>> getAttendanceHistory(
        @RequestParam(required = false) Long subjectId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        Authentication authentication
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(
            studentPortalService.getMyAttendanceHistory(authentication.getName(), subjectId, fromDate, toDate, pageable)
        );
    }

    @GetMapping("/attendance/summary")
    public ResponseEntity<List<SubjectAttendanceSummaryDto>> getAttendanceSummary(Authentication authentication) {
        return ResponseEntity.ok(studentPortalService.getMySubjectSummary(authentication.getName()));
    }
}
