package com.campus.attendance.controller;

import com.campus.attendance.dto.academic.AssignmentResponse;
import com.campus.attendance.dto.attendance.ClassStudentEligibilityDto;
import com.campus.attendance.service.AttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
@PreAuthorize("hasRole('FACULTY')")
public class FacultyController {

    private final AttendanceService attendanceService;

    public FacultyController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/classes")
    public ResponseEntity<List<AssignmentResponse>> getAssignedClasses(Authentication authentication) {
        return ResponseEntity.ok(attendanceService.getAssignedClasses(authentication.getName()));
    }

    @GetMapping("/classes/{classId}/students")
    public ResponseEntity<List<ClassStudentEligibilityDto>> getClassStudents(
        @PathVariable Long classId,
        Authentication authentication
    ) {
        return ResponseEntity.ok(attendanceService.getClassStudentsWithEligibility(classId, authentication.getName()));
    }
}
