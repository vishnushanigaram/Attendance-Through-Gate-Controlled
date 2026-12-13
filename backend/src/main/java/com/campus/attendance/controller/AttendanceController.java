package com.campus.attendance.controller;

import com.campus.attendance.dto.attendance.AttendanceCorrectionRequest;
import com.campus.attendance.dto.attendance.AttendanceSessionCreateRequest;
import com.campus.attendance.dto.attendance.AttendanceSessionResponse;
import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/sessions")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<AttendanceSessionResponse> submitSession(
        @Valid @RequestBody AttendanceSessionCreateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(attendanceService.submitAttendanceSession(request, authentication.getName()));
    }

    @PutMapping("/sessions/{sessionId}")
    @PreAuthorize("hasAnyRole('FACULTY', 'GATE_ADMIN')")
    public ResponseEntity<AttendanceSessionResponse> correctSession(
        @PathVariable Long sessionId,
        @Valid @RequestBody AttendanceCorrectionRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(attendanceService.correctAttendanceSession(sessionId, request, authentication.getName()));
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasAnyRole('FACULTY', 'GATE_ADMIN')")
    public ResponseEntity<PagedResponse<AttendanceSessionResponse>> getSessions(
        @RequestParam(required = false) Long classId,
        @RequestParam(required = false) Long subjectId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        Authentication authentication
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(
            attendanceService.getSessions(authentication.getName(), classId, subjectId, fromDate, toDate, pageable)
        );
    }

    @GetMapping("/sessions/{sessionId}")
    @PreAuthorize("hasAnyRole('FACULTY', 'GATE_ADMIN')")
    public ResponseEntity<AttendanceSessionResponse> getSessionById(
        @PathVariable Long sessionId,
        Authentication authentication
    ) {
        return ResponseEntity.ok(attendanceService.getSessionById(sessionId, authentication.getName()));
    }
}
