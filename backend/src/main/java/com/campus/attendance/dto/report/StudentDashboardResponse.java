package com.campus.attendance.dto.report;

import com.campus.attendance.dto.attendance.AttendanceRecordResponse;
import com.campus.attendance.enums.CampusStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class StudentDashboardResponse {
    private Long studentId;
    private String studentCode;
    private String fullName;
    private String email;
    private String department;
    private Integer semester;
    private CampusStatus campusStatus;
    private LocalDateTime lastGateActivityAt;
    private List<String> enrolledClasses;
    private BigDecimal totalHours;
    private BigDecimal presentHours;
    private BigDecimal absentHours;
    private double attendancePercentage;
    private List<SubjectAttendanceSummaryDto> subjectSummaries;
    private List<AttendanceRecordResponse> recentRecords;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public CampusStatus getCampusStatus() { return campusStatus; }
    public void setCampusStatus(CampusStatus campusStatus) { this.campusStatus = campusStatus; }

    public LocalDateTime getLastGateActivityAt() { return lastGateActivityAt; }
    public void setLastGateActivityAt(LocalDateTime lastGateActivityAt) { this.lastGateActivityAt = lastGateActivityAt; }

    public List<String> getEnrolledClasses() { return enrolledClasses; }
    public void setEnrolledClasses(List<String> enrolledClasses) { this.enrolledClasses = enrolledClasses; }

    public BigDecimal getTotalHours() { return totalHours; }
    public void setTotalHours(BigDecimal totalHours) { this.totalHours = totalHours; }

    public BigDecimal getPresentHours() { return presentHours; }
    public void setPresentHours(BigDecimal presentHours) { this.presentHours = presentHours; }

    public BigDecimal getAbsentHours() { return absentHours; }
    public void setAbsentHours(BigDecimal absentHours) { this.absentHours = absentHours; }

    public double getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(double attendancePercentage) { this.attendancePercentage = attendancePercentage; }

    public List<SubjectAttendanceSummaryDto> getSubjectSummaries() { return subjectSummaries; }
    public void setSubjectSummaries(List<SubjectAttendanceSummaryDto> subjectSummaries) { this.subjectSummaries = subjectSummaries; }

    public List<AttendanceRecordResponse> getRecentRecords() { return recentRecords; }
    public void setRecentRecords(List<AttendanceRecordResponse> recentRecords) { this.recentRecords = recentRecords; }
}
