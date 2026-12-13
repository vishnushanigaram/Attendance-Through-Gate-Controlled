package com.campus.attendance.dto.report;

import java.time.LocalDate;

public class DailyReportResponse {
    private LocalDate date;
    private long totalStudents;
    private long currentlyInsideCount;
    private long currentlyOutsideCount;
    private long entriesCount;
    private long exitsCount;
    private long attendanceSessionsCount;

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getCurrentlyInsideCount() { return currentlyInsideCount; }
    public void setCurrentlyInsideCount(long currentlyInsideCount) { this.currentlyInsideCount = currentlyInsideCount; }

    public long getCurrentlyOutsideCount() { return currentlyOutsideCount; }
    public void setCurrentlyOutsideCount(long currentlyOutsideCount) { this.currentlyOutsideCount = currentlyOutsideCount; }

    public long getEntriesCount() { return entriesCount; }
    public void setEntriesCount(long entriesCount) { this.entriesCount = entriesCount; }

    public long getExitsCount() { return exitsCount; }
    public void setExitsCount(long exitsCount) { this.exitsCount = exitsCount; }

    public long getAttendanceSessionsCount() { return attendanceSessionsCount; }
    public void setAttendanceSessionsCount(long attendanceSessionsCount) { this.attendanceSessionsCount = attendanceSessionsCount; }
}
