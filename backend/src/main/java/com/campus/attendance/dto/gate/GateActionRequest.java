package com.campus.attendance.dto.gate;

import jakarta.validation.constraints.NotBlank;

public class GateActionRequest {

    @NotBlank(message = "Student ID code is required")
    private String studentCode;

    private String remarks;

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
