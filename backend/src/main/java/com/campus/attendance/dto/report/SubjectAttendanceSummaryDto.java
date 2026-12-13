package com.campus.attendance.dto.report;

import java.math.BigDecimal;

public class SubjectAttendanceSummaryDto {
    private Long subjectId;
    private String subjectCode;
    private String subjectName;
    private String classCode;
    private long sessionsCount;
    private BigDecimal totalHours;
    private BigDecimal presentHours;
    private BigDecimal absentHours;
    private double attendancePercentage;

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getClassCode() { return classCode; }
    public void setClassCode(String classCode) { this.classCode = classCode; }

    public long getSessionsCount() { return sessionsCount; }
    public void setSessionsCount(long sessionsCount) { this.sessionsCount = sessionsCount; }

    public BigDecimal getTotalHours() { return totalHours; }
    public void setTotalHours(BigDecimal totalHours) { this.totalHours = totalHours; }

    public BigDecimal getPresentHours() { return presentHours; }
    public void setPresentHours(BigDecimal presentHours) { this.presentHours = presentHours; }

    public BigDecimal getAbsentHours() { return absentHours; }
    public void setAbsentHours(BigDecimal absentHours) { this.absentHours = absentHours; }

    public double getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(double attendancePercentage) { this.attendancePercentage = attendancePercentage; }
}
