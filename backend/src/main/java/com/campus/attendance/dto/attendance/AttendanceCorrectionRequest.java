package com.campus.attendance.dto.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class AttendanceCorrectionRequest {

    @NotBlank(message = "Correction reason is required")
    private String correctionReason;

    @NotEmpty(message = "Attendance records cannot be empty")
    @Valid
    private List<AttendanceRecordRequest> records;

    public String getCorrectionReason() { return correctionReason; }
    public void setCorrectionReason(String correctionReason) { this.correctionReason = correctionReason; }

    public List<AttendanceRecordRequest> getRecords() { return records; }
    public void setRecords(List<AttendanceRecordRequest> records) { this.records = records; }
}
