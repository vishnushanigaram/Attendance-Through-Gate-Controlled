package com.campus.attendance.dto.gate;

import com.campus.attendance.enums.CampusStatus;

import java.time.LocalDateTime;

public class CampusLogResponse {
    private Long id;
    private Long studentId;
    private String studentCode;
    private String studentName;
    private String department;
    private Integer semester;
    private CampusStatus currentCampusStatus;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private String entryAdminName;
    private String exitAdminName;
    private String remarks;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public CampusStatus getCurrentCampusStatus() { return currentCampusStatus; }
    public void setCurrentCampusStatus(CampusStatus currentCampusStatus) { this.currentCampusStatus = currentCampusStatus; }

    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }

    public LocalDateTime getExitTime() { return exitTime; }
    public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }

    public String getEntryAdminName() { return entryAdminName; }
    public void setEntryAdminName(String entryAdminName) { this.entryAdminName = entryAdminName; }

    public String getExitAdminName() { return exitAdminName; }
    public void setExitAdminName(String exitAdminName) { this.exitAdminName = exitAdminName; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
