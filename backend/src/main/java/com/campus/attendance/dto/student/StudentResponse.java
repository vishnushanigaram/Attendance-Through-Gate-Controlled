package com.campus.attendance.dto.student;

import com.campus.attendance.enums.CampusStatus;

import java.time.LocalDateTime;
import java.util.List;

public class StudentResponse {
    private Long id;
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private String studentCode;
    private String department;
    private Integer semester;
    private String phone;
    private CampusStatus campusStatus;
    private LocalDateTime lastGateActivityAt;
    private List<String> enrolledClasses;
    private Long primaryClassId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public CampusStatus getCampusStatus() { return campusStatus; }
    public void setCampusStatus(CampusStatus campusStatus) { this.campusStatus = campusStatus; }

    public LocalDateTime getLastGateActivityAt() { return lastGateActivityAt; }
    public void setLastGateActivityAt(LocalDateTime lastGateActivityAt) { this.lastGateActivityAt = lastGateActivityAt; }

    public List<String> getEnrolledClasses() { return enrolledClasses; }
    public void setEnrolledClasses(List<String> enrolledClasses) { this.enrolledClasses = enrolledClasses; }

    public Long getPrimaryClassId() { return primaryClassId; }
    public void setPrimaryClassId(Long primaryClassId) { this.primaryClassId = primaryClassId; }
}
