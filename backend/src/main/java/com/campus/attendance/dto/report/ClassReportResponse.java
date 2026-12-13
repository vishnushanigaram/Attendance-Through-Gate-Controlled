package com.campus.attendance.dto.report;

import java.math.BigDecimal;
import java.util.List;

public class ClassReportResponse {
    private Long classId;
    private String classCode;
    private String className;
    private long totalSessions;
    private double averageAttendancePercentage;
    private List<StudentAttendanceRow> studentSummaries;

    public static class StudentAttendanceRow {
        private Long studentId;
        private String studentCode;
        private String studentName;
        private BigDecimal totalHours;
        private BigDecimal presentHours;
        private BigDecimal absentHours;
        private double attendancePercentage;

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }

        public String getStudentCode() { return studentCode; }
        public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }

        public BigDecimal getTotalHours() { return totalHours; }
        public void setTotalHours(BigDecimal totalHours) { this.totalHours = totalHours; }

        public BigDecimal getPresentHours() { return presentHours; }
        public void setPresentHours(BigDecimal presentHours) { this.presentHours = presentHours; }

        public BigDecimal getAbsentHours() { return absentHours; }
        public void setAbsentHours(BigDecimal absentHours) { this.absentHours = absentHours; }

        public double getAttendancePercentage() { return attendancePercentage; }
        public void setAttendancePercentage(double attendancePercentage) { this.attendancePercentage = attendancePercentage; }
    }

    public Long getClassId() { return classId; }
    public void setClassId(Long classId) { this.classId = classId; }

    public String getClassCode() { return classCode; }
    public void setClassCode(String classCode) { this.classCode = classCode; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public long getTotalSessions() { return totalSessions; }
    public void setTotalSessions(long totalSessions) { this.totalSessions = totalSessions; }

    public double getAverageAttendancePercentage() { return averageAttendancePercentage; }
    public void setAverageAttendancePercentage(double averageAttendancePercentage) { this.averageAttendancePercentage = averageAttendancePercentage; }

    public List<StudentAttendanceRow> getStudentSummaries() { return studentSummaries; }
    public void setStudentSummaries(List<StudentAttendanceRow> studentSummaries) { this.studentSummaries = studentSummaries; }
}
