package com.campus.attendance.service;

import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.dto.gate.CampusLogResponse;
import com.campus.attendance.dto.gate.DailyGateStatsDto;
import com.campus.attendance.dto.gate.GateActionRequest;
import com.campus.attendance.dto.student.StudentResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface GateService {
    CampusLogResponse recordEntry(GateActionRequest request, String adminUsername);
    CampusLogResponse recordExit(GateActionRequest request, String adminUsername);
    PagedResponse<StudentResponse> getPresentStudents(String query, Pageable pageable);
    PagedResponse<StudentResponse> getExitedStudents(String query, Pageable pageable);
    PagedResponse<CampusLogResponse> getGateHistory(String query, LocalDate date, boolean openOnly, Pageable pageable);
    PagedResponse<CampusLogResponse> getStudentGateHistory(String studentCode, Pageable pageable);
    DailyGateStatsDto getDailyGateStats(LocalDate date);
}
