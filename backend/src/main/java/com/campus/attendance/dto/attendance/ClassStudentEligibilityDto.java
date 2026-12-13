package com.campus.attendance.dto.attendance;

import com.campus.attendance.enums.CampusStatus;

public class ClassStudentEligibilityDto {
    private Long studentId;
    private String studentCode;
    private String fullName;
    private String email;
    private String department;
    private Integer semester;
    private CampusStatus campusStatus;
    private boolean eligibleForPresent;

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

    public boolean isEligibleForPresent() { return eligibleForPresent; }
    public void setEligibleForPresent(boolean eligibleForPresent) { this.eligibleForPresent = eligibleForPresent; }
}
