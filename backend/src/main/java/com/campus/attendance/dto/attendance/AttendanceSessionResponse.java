package com.campus.attendance.dto.attendance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AttendanceSessionResponse {
    private Long id;
    private Long facultyId;
    private String facultyName;
    private Long classId;
    private String classCode;
    private String className;
    private Long subjectId;
    private String subjectCode;
    private String subjectName;
    private LocalDate sessionDate;
    private Integer sessionSlot;
    private BigDecimal durationHours;
    private String topic;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
    private String lastCorrectedByName;
    private String correctionReason;
    private long presentCount;
    private long absentCount;
    private List<AttendanceRecordResponse> records;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFacultyId() { return facultyId; }
    public void setFacultyId(Long facultyId) { this.facultyId = facultyId; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    public Long getClassId() { return classId; }
    public void setClassId(Long classId) { this.classId = classId; }

    public String getClassCode() { return classCode; }
    public void setClassCode(String classCode) { this.classCode = classCode; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }

    public Integer getSessionSlot() { return sessionSlot; }
    public void setSessionSlot(Integer sessionSlot) { this.sessionSlot = sessionSlot; }

    public BigDecimal getDurationHours() { return durationHours; }
    public void setDurationHours(BigDecimal durationHours) { this.durationHours = durationHours; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getLastCorrectedByName() { return lastCorrectedByName; }
    public void setLastCorrectedByName(String lastCorrectedByName) { this.lastCorrectedByName = lastCorrectedByName; }

    public String getCorrectionReason() { return correctionReason; }
    public void setCorrectionReason(String correctionReason) { this.correctionReason = correctionReason; }

    public long getPresentCount() { return presentCount; }
    public void setPresentCount(long presentCount) { this.presentCount = presentCount; }

    public long getAbsentCount() { return absentCount; }
    public void setAbsentCount(long absentCount) { this.absentCount = absentCount; }

    public List<AttendanceRecordResponse> getRecords() { return records; }
    public void setRecords(List<AttendanceRecordResponse> records) { this.records = records; }
}
