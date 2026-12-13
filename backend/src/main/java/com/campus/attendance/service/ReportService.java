package com.campus.attendance.service;

import com.campus.attendance.dto.report.ClassReportResponse;
import com.campus.attendance.dto.report.DailyReportResponse;
import com.campus.attendance.dto.report.StudentReportResponse;

import java.time.LocalDate;

public interface ReportService {
    DailyReportResponse getDailyReport(LocalDate date);
    ClassReportResponse getClassReport(Long classId, String requesterUsername);
    StudentReportResponse getStudentReport(Long studentId);
}
