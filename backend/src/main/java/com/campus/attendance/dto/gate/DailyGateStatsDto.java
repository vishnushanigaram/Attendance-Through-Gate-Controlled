package com.campus.attendance.dto.gate;

import java.time.LocalDate;

public class DailyGateStatsDto {
    private LocalDate date;
    private long totalRegisteredStudents;
    private long currentlyInsideCount;
    private long currentlyOutsideCount;
    private long entriesOnDate;
    private long exitsOnDate;

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public long getTotalRegisteredStudents() { return totalRegisteredStudents; }
    public void setTotalRegisteredStudents(long totalRegisteredStudents) { this.totalRegisteredStudents = totalRegisteredStudents; }

    public long getCurrentlyInsideCount() { return currentlyInsideCount; }
    public void setCurrentlyInsideCount(long currentlyInsideCount) { this.currentlyInsideCount = currentlyInsideCount; }

    public long getCurrentlyOutsideCount() { return currentlyOutsideCount; }
    public void setCurrentlyOutsideCount(long currentlyOutsideCount) { this.currentlyOutsideCount = currentlyOutsideCount; }

    public long getEntriesOnDate() { return entriesOnDate; }
    public void setEntriesOnDate(long entriesOnDate) { this.entriesOnDate = entriesOnDate; }

    public long getExitsOnDate() { return exitsOnDate; }
    public void setExitsOnDate(long exitsOnDate) { this.exitsOnDate = exitsOnDate; }
}
