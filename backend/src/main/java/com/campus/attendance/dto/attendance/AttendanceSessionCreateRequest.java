package com.campus.attendance.dto.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class AttendanceSessionCreateRequest {

    @NotNull(message = "Class ID is required")
    private Long classId;

    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    @NotNull(message = "Session date is required")
    private LocalDate sessionDate;

    @Min(value = 1, message = "Session slot must be >= 1")
    private Integer sessionSlot = 1;

    @DecimalMin(value = "0.25", message = "Duration hours must be at least 0.25")
    private BigDecimal durationHours = BigDecimal.ONE;

    private String topic;

    @NotEmpty(message = "Attendance records cannot be empty")
    @Valid
    private List<AttendanceRecordRequest> records;

    public Long getClassId() { return classId; }
    public void setClassId(Long classId) { this.classId = classId; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }

    public Integer getSessionSlot() { return sessionSlot; }
    public void setSessionSlot(Integer sessionSlot) { this.sessionSlot = sessionSlot; }

    public BigDecimal getDurationHours() { return durationHours; }
    public void setDurationHours(BigDecimal durationHours) { this.durationHours = durationHours; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public List<AttendanceRecordRequest> getRecords() { return records; }
    public void setRecords(List<AttendanceRecordRequest> records) { this.records = records; }
}
