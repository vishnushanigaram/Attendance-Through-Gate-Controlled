package com.campus.attendance.service.impl;

import com.campus.attendance.dto.attendance.AttendanceRecordResponse;
import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.dto.report.StudentDashboardResponse;
import com.campus.attendance.dto.report.SubjectAttendanceSummaryDto;
import com.campus.attendance.entity.AttendanceRecord;
import com.campus.attendance.entity.ClassStudent;
import com.campus.attendance.entity.Student;
import com.campus.attendance.entity.Subject;
import com.campus.attendance.entity.User;
import com.campus.attendance.enums.AttendanceStatus;
import com.campus.attendance.exception.ResourceNotFoundException;
import com.campus.attendance.mapper.AttendanceMapper;
import com.campus.attendance.repository.AttendanceRecordRepository;
import com.campus.attendance.repository.ClassStudentRepository;
import com.campus.attendance.repository.StudentRepository;
import com.campus.attendance.repository.UserRepository;
import com.campus.attendance.service.StudentPortalService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentPortalServiceImpl implements StudentPortalService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ClassStudentRepository classStudentRepository;
    private final AttendanceRecordRepository recordRepository;
    private final AttendanceMapper mapper;

    public StudentPortalServiceImpl(
        UserRepository userRepository,
        StudentRepository studentRepository,
        ClassStudentRepository classStudentRepository,
        AttendanceRecordRepository recordRepository,
        AttendanceMapper mapper
    ) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.classStudentRepository = classStudentRepository;
        this.recordRepository = recordRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardResponse getMyDashboard(String username) {
        Student student = getStudentByUsername(username);
        return buildDashboard(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardResponse getDashboardForStudentId(Long studentId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        return buildDashboard(student);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AttendanceRecordResponse> getMyAttendanceHistory(
        String username, Long subjectId, LocalDate fromDate, LocalDate toDate, Pageable pageable
    ) {
        Student student = getStudentByUsername(username);
        Page<AttendanceRecord> page = recordRepository.searchStudentRecords(
            student.getId(), subjectId, fromDate, toDate, pageable
        );
        List<AttendanceRecordResponse> content = page.getContent().stream()
            .map(mapper::toAttendanceRecordResponse)
            .toList();
        return new PagedResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubjectAttendanceSummaryDto> getMySubjectSummary(String username) {
        Student student = getStudentByUsername(username);
        List<AttendanceRecord> records = recordRepository.findAllByStudentIdWithSession(student.getId());
        return computeSubjectSummaries(records);
    }

    private StudentDashboardResponse buildDashboard(Student student) {
        List<ClassStudent> enrollments = classStudentRepository.findByStudentIdWithClass(student.getId());
        List<AttendanceRecord> records = recordRepository.findAllByStudentIdWithSession(student.getId());

        BigDecimal totalHours = BigDecimal.ZERO;
        BigDecimal presentHours = BigDecimal.ZERO;

        for (AttendanceRecord record : records) {
            BigDecimal duration = record.getSession().getDurationHours();
            totalHours = totalHours.add(duration);
            if (record.getStatus() == AttendanceStatus.PRESENT) {
                presentHours = presentHours.add(duration);
            }
        }
        BigDecimal absentHours = totalHours.subtract(presentHours);

        StudentDashboardResponse dto = new StudentDashboardResponse();
        dto.setStudentId(student.getId());
        dto.setStudentCode(student.getStudentCode());
        dto.setFullName(student.getUser().getFullName());
        dto.setEmail(student.getUser().getEmail());
        dto.setDepartment(student.getDepartment());
        dto.setSemester(student.getSemester());
        dto.setCampusStatus(student.getCampusStatus());
        dto.setLastGateActivityAt(student.getLastGateActivityAt());
        dto.setEnrolledClasses(
            enrollments.stream()
                .map(cs -> cs.getSchoolClass().getClassCode() + " - " + cs.getSchoolClass().getName())
                .toList()
        );
        dto.setTotalHours(totalHours);
        dto.setPresentHours(presentHours);
        dto.setAbsentHours(absentHours);
        dto.setAttendancePercentage(calculatePercentage(presentHours, totalHours));
        dto.setSubjectSummaries(computeSubjectSummaries(records));
        dto.setRecentRecords(
            records.stream().limit(10).map(mapper::toAttendanceRecordResponse).toList()
        );
        return dto;
    }

    private List<SubjectAttendanceSummaryDto> computeSubjectSummaries(List<AttendanceRecord> records) {
        Map<Long, SubjectAccumulator> grouped = new LinkedHashMap<>();
        for (AttendanceRecord record : records) {
            Subject subject = record.getSession().getSubject();
            SubjectAccumulator acc = grouped.computeIfAbsent(
                subject.getId(),
                id -> new SubjectAccumulator(
                    subject.getId(),
                    subject.getSubjectCode(),
                    subject.getName(),
                    record.getSession().getSchoolClass().getClassCode()
                )
            );
            acc.sessionsCount++;
            BigDecimal duration = record.getSession().getDurationHours();
            acc.totalHours = acc.totalHours.add(duration);
            if (record.getStatus() == AttendanceStatus.PRESENT) {
                acc.presentHours = acc.presentHours.add(duration);
            }
        }

        List<SubjectAttendanceSummaryDto> result = new ArrayList<>();
        for (SubjectAccumulator acc : grouped.values()) {
            SubjectAttendanceSummaryDto dto = new SubjectAttendanceSummaryDto();
            dto.setSubjectId(acc.subjectId);
            dto.setSubjectCode(acc.subjectCode);
            dto.setSubjectName(acc.subjectName);
            dto.setClassCode(acc.classCode);
            dto.setSessionsCount(acc.sessionsCount);
            dto.setTotalHours(acc.totalHours);
            dto.setPresentHours(acc.presentHours);
            dto.setAbsentHours(acc.totalHours.subtract(acc.presentHours));
            dto.setAttendancePercentage(calculatePercentage(acc.presentHours, acc.totalHours));
            result.add(dto);
        }
        return result;
    }

    public static double calculatePercentage(BigDecimal presentHours, BigDecimal totalHours) {
        if (totalHours == null || totalHours.compareTo(BigDecimal.ZERO) <= 0) {
            return 0.0;
        }
        return presentHours
            .multiply(BigDecimal.valueOf(100))
            .divide(totalHours, 2, RoundingMode.HALF_UP)
            .doubleValue();
    }

    private Student getStudentByUsername(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return studentRepository.findByUserId(user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user: " + username));
    }

    private static class SubjectAccumulator {
        final Long subjectId;
        final String subjectCode;
        final String subjectName;
        final String classCode;
        long sessionsCount = 0;
        BigDecimal totalHours = BigDecimal.ZERO;
        BigDecimal presentHours = BigDecimal.ZERO;

        SubjectAccumulator(Long subjectId, String subjectCode, String subjectName, String classCode) {
            this.subjectId = subjectId;
            this.subjectCode = subjectCode;
            this.subjectName = subjectName;
            this.classCode = classCode;
        }
    }
}
