package com.campus.attendance.controller;

import com.campus.attendance.dto.academic.*;
import com.campus.attendance.service.AcademicService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AcademicController {

    private final AcademicService academicService;

    public AcademicController(AcademicService academicService) {
        this.academicService = academicService;
    }

    @GetMapping("/faculty")
    @PreAuthorize("hasRole('GATE_ADMIN')")
    public ResponseEntity<List<FacultyResponse>> getAllFaculty() {
        return ResponseEntity.ok(academicService.getAllFaculty());
    }

    @PostMapping("/faculty")
    @PreAuthorize("hasRole('GATE_ADMIN')")
    public ResponseEntity<FacultyResponse> createFaculty(@Valid @RequestBody FacultyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(academicService.createFaculty(request));
    }

    @GetMapping("/classes")
    @PreAuthorize("hasAnyRole('GATE_ADMIN', 'FACULTY')")
    public ResponseEntity<List<ClassResponse>> getAllClasses() {
        return ResponseEntity.ok(academicService.getAllClasses());
    }

    @PostMapping("/classes")
    @PreAuthorize("hasRole('GATE_ADMIN')")
    public ResponseEntity<ClassResponse> createClass(@Valid @RequestBody ClassRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(academicService.createClass(request));
    }

    @PostMapping("/classes/{classId}/students/{studentId}")
    @PreAuthorize("hasRole('GATE_ADMIN')")
    public ResponseEntity<Void> enrollStudent(@PathVariable Long classId, @PathVariable Long studentId) {
        academicService.enrollStudentInClass(classId, studentId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/subjects")
    @PreAuthorize("hasAnyRole('GATE_ADMIN', 'FACULTY')")
    public ResponseEntity<List<SubjectResponse>> getSubjects(@RequestParam(required = false) Long classId) {
        return ResponseEntity.ok(academicService.getSubjects(classId));
    }

    @PostMapping("/subjects")
    @PreAuthorize("hasRole('GATE_ADMIN')")
    public ResponseEntity<SubjectResponse> createSubject(@Valid @RequestBody SubjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(academicService.createSubject(request));
    }

    @GetMapping("/assignments")
    @PreAuthorize("hasRole('GATE_ADMIN')")
    public ResponseEntity<List<AssignmentResponse>> getAllAssignments() {
        return ResponseEntity.ok(academicService.getAllAssignments());
    }

    @PostMapping("/assignments")
    @PreAuthorize("hasRole('GATE_ADMIN')")
    public ResponseEntity<AssignmentResponse> createAssignment(@Valid @RequestBody AssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(academicService.createAssignment(request));
    }
}
