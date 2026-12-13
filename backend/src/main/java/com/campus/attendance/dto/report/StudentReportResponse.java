package com.campus.attendance.dto.report;

import com.campus.attendance.dto.gate.CampusLogResponse;

import java.util.List;

public class StudentReportResponse {
    private StudentDashboardResponse attendanceSummary;
    private List<CampusLogResponse> recentGateLogs;

    public StudentDashboardResponse getAttendanceSummary() { return attendanceSummary; }
    public void setAttendanceSummary(StudentDashboardResponse attendanceSummary) { this.attendanceSummary = attendanceSummary; }

    public List<CampusLogResponse> getRecentGateLogs() { return recentGateLogs; }
    public void setRecentGateLogs(List<CampusLogResponse> recentGateLogs) { this.recentGateLogs = recentGateLogs; }
}
