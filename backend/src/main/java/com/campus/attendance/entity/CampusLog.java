package com.campus.attendance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "campus_logs",
    indexes = {
        @Index(name = "idx_campus_logs_student_exit", columnList = "student_id, exit_time"),
        @Index(name = "idx_campus_logs_entry_time", columnList = "entry_time"),
        @Index(name = "idx_campus_logs_exit_time", columnList = "exit_time")
    }
)
public class CampusLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, foreignKey = @ForeignKey(name = "fk_campus_logs_student"))
    private Student student;

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;

    @Column(name = "exit_time")
    private LocalDateTime exitTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entry_admin_id", nullable = false, foreignKey = @ForeignKey(name = "fk_campus_logs_entry_admin"))
    private User entryAdmin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exit_admin_id", foreignKey = @ForeignKey(name = "fk_campus_logs_exit_admin"))
    private User exitAdmin;

    @Column(length = 255)
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }

    public LocalDateTime getExitTime() { return exitTime; }
    public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }

    public User getEntryAdmin() { return entryAdmin; }
    public void setEntryAdmin(User entryAdmin) { this.entryAdmin = entryAdmin; }

    public User getExitAdmin() { return exitAdmin; }
    public void setExitAdmin(User exitAdmin) { this.exitAdmin = exitAdmin; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
