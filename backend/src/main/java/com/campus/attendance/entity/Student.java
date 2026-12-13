package com.campus.attendance.entity;

import com.campus.attendance.enums.CampusStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "students",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_students_user", columnNames = "user_id"),
        @UniqueConstraint(name = "uk_students_code", columnNames = "student_code")
    },
    indexes = {
        @Index(name = "idx_students_campus_status", columnList = "campus_status"),
        @Index(name = "idx_students_dept_sem", columnList = "department, semester")
    }
)
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_students_user"))
    private User user;

    @Column(name = "student_code", nullable = false, length = 30)
    private String studentCode;

    @Column(nullable = false, length = 80)
    private String department;

    @Column(nullable = false)
    private Integer semester;

    @Column(length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "campus_status", nullable = false, length = 20)
    private CampusStatus campusStatus = CampusStatus.OUTSIDE;

    @Column(name = "last_gate_activity_at")
    private LocalDateTime lastGateActivityAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.campusStatus == null) {
            this.campusStatus = CampusStatus.OUTSIDE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
