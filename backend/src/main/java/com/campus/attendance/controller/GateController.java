package com.campus.attendance.controller;

import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.dto.gate.CampusLogResponse;
import com.campus.attendance.dto.gate.DailyGateStatsDto;
import com.campus.attendance.dto.gate.GateActionRequest;
import com.campus.attendance.dto.student.StudentResponse;
import com.campus.attendance.service.GateService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/gate")
@PreAuthorize("hasRole('GATE_ADMIN')")
public class GateController {

    private final GateService gateService;

    public GateController(GateService gateService) {
        this.gateService = gateService;
    }

    @PostMapping("/entry")
    public ResponseEntity<CampusLogResponse> recordEntry(
        @Valid @RequestBody GateActionRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(gateService.recordEntry(request, authentication.getName()));
    }

    @PostMapping("/exit")
    public ResponseEntity<CampusLogResponse> recordExit(
        @Valid @RequestBody GateActionRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(gateService.recordExit(request, authentication.getName()));
    }

    @GetMapping("/present-students")
    public ResponseEntity<PagedResponse<StudentResponse>> getPresentStudents(
        @RequestParam(required = false) String query,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lastGateActivityAt").descending());
        return ResponseEntity.ok(gateService.getPresentStudents(query, pageable));
    }

    @GetMapping("/exited-students")
    public ResponseEntity<PagedResponse<StudentResponse>> getExitedStudents(
        @RequestParam(required = false) String query,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lastGateActivityAt").descending());
        return ResponseEntity.ok(gateService.getExitedStudents(query, pageable));
    }

    @GetMapping("/history")
    public ResponseEntity<PagedResponse<CampusLogResponse>> getGateHistory(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @RequestParam(defaultValue = "false") boolean openOnly,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(gateService.getGateHistory(query, date, openOnly, pageable));
    }

    @GetMapping("/student/{studentCode}/history")
    public ResponseEntity<PagedResponse<CampusLogResponse>> getStudentGateHistory(
        @PathVariable String studentCode,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(gateService.getStudentGateHistory(studentCode, pageable));
    }

    @GetMapping("/stats")
    public ResponseEntity<DailyGateStatsDto> getDailyStats(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(gateService.getDailyGateStats(date));
    }
}
