package com.campus.attendance.service.impl;

import com.campus.attendance.dto.gate.CampusLogResponse;
import com.campus.attendance.dto.report.ClassReportResponse;
import com.campus.attendance.dto.report.DailyReportResponse;
import com.campus.attendance.dto.report.StudentDashboardResponse;
import com.campus.attendance.dto.report.StudentReportResponse;
import com.campus.attendance.entity.*;
import com.campus.attendance.enums.AttendanceStatus;
import com.campus.attendance.enums.CampusStatus;
import com.campus.attendance.enums.Role;
import com.campus.attendance.exception.ResourceNotFoundException;
import com.campus.attendance.exception.UnauthorizedActionException;
import com.campus.attendance.mapper.AttendanceMapper;
import com.campus.attendance.repository.*;
import com.campus.attendance.service.ReportService;
import com.campus.attendance.service.StudentPortalService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    private final StudentRepository studentRepository;
    private final CampusLogRepository campusLogRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final ClassStudentRepository classStudentRepository;
    private final UserRepository userRepository;
    private final FacultyRepository facultyRepository;
    private final FacultyAssignmentRepository facultyAssignmentRepository;
    private final StudentPortalService studentPortalService;
    private final AttendanceMapper mapper;

    public ReportServiceImpl(
        StudentRepository studentRepository,
        CampusLogRepository campusLogRepository,
        AttendanceSessionRepository sessionRepository,
        AttendanceRecordRepository recordRepository,
        SchoolClassRepository schoolClassRepository,
        ClassStudentRepository classStudentRepository,
        UserRepository userRepository,
        FacultyRepository facultyRepository,
        FacultyAssignmentRepository facultyAssignmentRepository,
        StudentPortalService studentPortalService,
        AttendanceMapper mapper
    ) {
        this.studentRepository = studentRepository;
        this.campusLogRepository = campusLogRepository;
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.classStudentRepository = classStudentRepository;
        this.userRepository = userRepository;
        this.facultyRepository = facultyRepository;
        this.facultyAssignmentRepository = facultyAssignmentRepository;
        this.studentPortalService = studentPortalService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public DailyReportResponse getDailyReport(LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now();
        LocalDateTime start = target.atStartOfDay();
        LocalDateTime end = target.plusDays(1).atStartOfDay();

        long insideCount = studentRepository.countByCampusStatus(CampusStatus.INSIDE);
        long outsideCount = studentRepository.countByCampusStatus(CampusStatus.OUTSIDE);

        DailyReportResponse report = new DailyReportResponse();
        report.setDate(target);
        report.setTotalStudents(insideCount + outsideCount);
        report.setCurrentlyInsideCount(insideCount);
        report.setCurrentlyOutsideCount(outsideCount);
        report.setEntriesCount(campusLogRepository.countByEntryTimeBetween(start, end));
        report.setExitsCount(campusLogRepository.countByExitTimeBetween(start, end));
        report.setAttendanceSessionsCount(sessionRepository.countBySessionDate(target));
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public ClassReportResponse getClassReport(Long classId, String requesterUsername) {
        User requester = userRepository.findByUsernameIgnoreCase(requesterUsername)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + requesterUsername));

        if (requester.getRole() == Role.FACULTY) {
            Faculty faculty = facultyRepository.findByUserId(requester.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found."));
            if (!facultyAssignmentRepository.existsByFacultyIdAndSchoolClassId(faculty.getId(), classId)) {
                throw new UnauthorizedActionException("You are not assigned to class ID: " + classId);
            }
        }

        SchoolClass schoolClass = schoolClassRepository.findById(classId)
            .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + classId));

        List<ClassStudent> enrollments = classStudentRepository.findActiveByClassId(classId);
        List<AttendanceSession> sessions = sessionRepository.findBySchoolClassId(classId);
        List<AttendanceRecord> records = recordRepository.findAllByClassIdWithDetails(classId);

        Map<Long, StudentHours> hoursByStudent = new LinkedHashMap<>();
        for (ClassStudent cs : enrollments) {
            Student s = cs.getStudent();
            hoursByStudent.put(s.getId(), new StudentHours(s.getId(), s.getStudentCode(), s.getUser().getFullName()));
        }

        for (AttendanceRecord record : records) {
            StudentHours sh = hoursByStudent.get(record.getStudent().getId());
            if (sh != null) {
                BigDecimal duration = record.getSession().getDurationHours();
                sh.totalHours = sh.totalHours.add(duration);
                if (record.getStatus() == AttendanceStatus.PRESENT) {
                    sh.presentHours = sh.presentHours.add(duration);
                }
            }
        }

        List<ClassReportResponse.StudentAttendanceRow> rows = new ArrayList<>();
        double pctSum = 0.0;
        for (StudentHours sh : hoursByStudent.values()) {
            ClassReportResponse.StudentAttendanceRow row = new ClassReportResponse.StudentAttendanceRow();
            row.setStudentId(sh.studentId);
            row.setStudentCode(sh.studentCode);
            row.setStudentName(sh.studentName);
            row.setTotalHours(sh.totalHours);
            row.setPresentHours(sh.presentHours);
            row.setAbsentHours(sh.totalHours.subtract(sh.presentHours));
            double pct = StudentPortalServiceImpl.calculatePercentage(sh.presentHours, sh.totalHours);
            row.setAttendancePercentage(pct);
            pctSum += pct;
            rows.add(row);
        }

        ClassReportResponse report = new ClassReportResponse();
        report.setClassId(schoolClass.getId());
        report.setClassCode(schoolClass.getClassCode());
        report.setClassName(schoolClass.getName());
        report.setTotalSessions(sessions.size());
        report.setAverageAttendancePercentage(rows.isEmpty() ? 0.0 : Math.round((pctSum / rows.size()) * 100.0) / 100.0);
        report.setStudentSummaries(rows);
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentReportResponse getStudentReport(Long studentId) {
        StudentDashboardResponse summary = studentPortalService.getDashboardForStudentId(studentId);
        List<CampusLogResponse> gateLogs = campusLogRepository
            .findByStudentCodeOrderByEntryTimeDesc(summary.getStudentCode(), PageRequest.of(0, 15))
            .getContent()
            .stream()
            .map(mapper::toCampusLogResponse)
            .toList();

        StudentReportResponse response = new StudentReportResponse();
        response.setAttendanceSummary(summary);
        response.setRecentGateLogs(gateLogs);
        return response;
    }

    private static class StudentHours {
        final Long studentId;
        final String studentCode;
        final String studentName;
        BigDecimal totalHours = BigDecimal.ZERO;
        BigDecimal presentHours = BigDecimal.ZERO;

        StudentHours(Long studentId, String studentCode, String studentName) {
            this.studentId = studentId;
            this.studentCode = studentCode;
            this.studentName = studentName;
        }
    }
}
