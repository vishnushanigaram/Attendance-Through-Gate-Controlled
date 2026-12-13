package com.campus.attendance.dto.attendance;

import com.campus.attendance.enums.AttendanceStatus;
import com.campus.attendance.enums.CampusStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AttendanceRecordResponse {
    private Long id;
    private Long sessionId;
    private Long studentId;
    private String studentCode;
    private String studentName;
    private AttendanceStatus status;
    private CampusStatus campusStatusAtMarking;
    private LocalDate sessionDate;
    private Integer sessionSlot;
    private BigDecimal durationHours;
    private String classCode;
    private String subjectCode;
    private String subjectName;
    private String facultyName;
    private String topic;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }

    public CampusStatus getCampusStatusAtMarking() { return campusStatusAtMarking; }
    public void setCampusStatusAtMarking(CampusStatus campusStatusAtMarking) { this.campusStatusAtMarking = campusStatusAtMarking; }

    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }

    public Integer getSessionSlot() { return sessionSlot; }
    public void setSessionSlot(Integer sessionSlot) { this.sessionSlot = sessionSlot; }

    public BigDecimal getDurationHours() { return durationHours; }
    public void setDurationHours(BigDecimal durationHours) { this.durationHours = durationHours; }

    public String getClassCode() { return classCode; }
    public void setClassCode(String classCode) { this.classCode = classCode; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
}
