package com.campus.attendance.controller;

import com.campus.attendance.dto.report.ClassReportResponse;
import com.campus.attendance.dto.report.DailyReportResponse;
import com.campus.attendance.dto.report.StudentReportResponse;
import com.campus.attendance.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/daily")
    @PreAuthorize("hasRole('GATE_ADMIN')")
    public ResponseEntity<DailyReportResponse> getDailyReport(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(reportService.getDailyReport(date));
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('GATE_ADMIN', 'FACULTY')")
    public ResponseEntity<ClassReportResponse> getClassReport(
        @PathVariable Long classId,
        Authentication authentication
    ) {
        return ResponseEntity.ok(reportService.getClassReport(classId, authentication.getName()));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('GATE_ADMIN')")
    public ResponseEntity<StudentReportResponse> getStudentReport(@PathVariable Long studentId) {
        return ResponseEntity.ok(reportService.getStudentReport(studentId));
    }
}
