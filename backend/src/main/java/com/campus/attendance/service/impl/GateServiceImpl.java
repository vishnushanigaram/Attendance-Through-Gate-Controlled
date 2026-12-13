package com.campus.attendance.service.impl;

import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.dto.gate.CampusLogResponse;
import com.campus.attendance.dto.gate.DailyGateStatsDto;
import com.campus.attendance.dto.gate.GateActionRequest;
import com.campus.attendance.dto.student.StudentResponse;
import com.campus.attendance.entity.CampusLog;
import com.campus.attendance.entity.Student;
import com.campus.attendance.entity.User;
import com.campus.attendance.enums.CampusStatus;
import com.campus.attendance.exception.BusinessRuleException;
import com.campus.attendance.exception.ConflictException;
import com.campus.attendance.exception.ResourceNotFoundException;
import com.campus.attendance.mapper.AttendanceMapper;
import com.campus.attendance.repository.CampusLogRepository;
import com.campus.attendance.repository.ClassStudentRepository;
import com.campus.attendance.repository.StudentRepository;
import com.campus.attendance.repository.UserRepository;
import com.campus.attendance.service.GateService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GateServiceImpl implements GateService {

    private final StudentRepository studentRepository;
    private final CampusLogRepository campusLogRepository;
    private final UserRepository userRepository;
    private final ClassStudentRepository classStudentRepository;
    private final AttendanceMapper mapper;

    public GateServiceImpl(
        StudentRepository studentRepository,
        CampusLogRepository campusLogRepository,
        UserRepository userRepository,
        ClassStudentRepository classStudentRepository,
        AttendanceMapper mapper
    ) {
        this.studentRepository = studentRepository;
        this.campusLogRepository = campusLogRepository;
        this.userRepository = userRepository;
        this.classStudentRepository = classStudentRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public CampusLogResponse recordEntry(GateActionRequest request, String adminUsername) {
        User admin = userRepository.findByUsernameIgnoreCase(adminUsername)
            .orElseThrow(() -> new ResourceNotFoundException("Admin user not found: " + adminUsername));

        String studentCode = request.getStudentCode().trim();
        Student student = studentRepository.findByStudentCodeForUpdate(studentCode)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentCode));

        if (!student.getUser().isActive()) {
            throw new BusinessRuleException("Student account '" + studentCode + "' is deactivated.");
        }
        if (student.getCampusStatus() == CampusStatus.INSIDE) {
            throw new ConflictException("Student " + student.getStudentCode() + " is already INSIDE campus. Duplicate entry rejected.");
        }

        LocalDateTime now = LocalDateTime.now();

        CampusLog log = new CampusLog();
        log.setStudent(student);
        log.setEntryTime(now);
        log.setEntryAdmin(admin);
        log.setRemarks(request.getRemarks());
        CampusLog savedLog = campusLogRepository.save(log);

        student.setCampusStatus(CampusStatus.INSIDE);
        student.setLastGateActivityAt(now);
        studentRepository.save(student);

        return mapper.toCampusLogResponse(savedLog);
    }

    @Override
    @Transactional
    public CampusLogResponse recordExit(GateActionRequest request, String adminUsername) {
        User admin = userRepository.findByUsernameIgnoreCase(adminUsername)
            .orElseThrow(() -> new ResourceNotFoundException("Admin user not found: " + adminUsername));

        String studentCode = request.getStudentCode().trim();
        Student student = studentRepository.findByStudentCodeForUpdate(studentCode)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentCode));

        if (student.getCampusStatus() == CampusStatus.OUTSIDE) {
            throw new ConflictException("Student " + student.getStudentCode() + " is already OUTSIDE campus. Cannot record exit without an active entry.");
        }

        CampusLog openLog = campusLogRepository
            .findFirstByStudentIdAndExitTimeIsNullOrderByEntryTimeDesc(student.getId())
            .orElseThrow(() -> new ConflictException("No open gate entry found for student " + student.getStudentCode()));

        LocalDateTime now = LocalDateTime.now();
        openLog.setExitTime(now);
        openLog.setExitAdmin(admin);
        if (StringUtils.hasText(request.getRemarks())) {
            String combined = StringUtils.hasText(openLog.getRemarks())
                ? openLog.getRemarks() + " | Exit: " + request.getRemarks().trim()
                : request.getRemarks().trim();
            openLog.setRemarks(combined);
        }
        CampusLog savedLog = campusLogRepository.save(openLog);

        student.setCampusStatus(CampusStatus.OUTSIDE);
        student.setLastGateActivityAt(now);
        studentRepository.save(student);

        return mapper.toCampusLogResponse(savedLog);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> getPresentStudents(String query, Pageable pageable) {
        return getStudentsByStatus(query, CampusStatus.INSIDE, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> getExitedStudents(String query, Pageable pageable) {
        return getStudentsByStatus(query, CampusStatus.OUTSIDE, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CampusLogResponse> getGateHistory(String query, LocalDate date, boolean openOnly, Pageable pageable) {
        LocalDateTime start = date != null ? date.atStartOfDay() : null;
        LocalDateTime end = date != null ? date.plusDays(1).atStartOfDay() : null;
        Page<CampusLog> page = campusLogRepository.searchLogs(query, start, end, openOnly, pageable);
        List<CampusLogResponse> content = page.getContent().stream().map(mapper::toCampusLogResponse).toList();
        return new PagedResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CampusLogResponse> getStudentGateHistory(String studentCode, Pageable pageable) {
        if (!studentRepository.existsByStudentCodeIgnoreCase(studentCode.trim())) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentCode);
        }
        Page<CampusLog> page = campusLogRepository.findByStudentCodeOrderByEntryTimeDesc(studentCode.trim(), pageable);
        List<CampusLogResponse> content = page.getContent().stream().map(mapper::toCampusLogResponse).toList();
        return new PagedResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public DailyGateStatsDto getDailyGateStats(LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now();
        LocalDateTime start = target.atStartOfDay();
        LocalDateTime end = target.plusDays(1).atStartOfDay();

        long insideCount = studentRepository.countByCampusStatus(CampusStatus.INSIDE);
        long outsideCount = studentRepository.countByCampusStatus(CampusStatus.OUTSIDE);

        DailyGateStatsDto dto = new DailyGateStatsDto();
        dto.setDate(target);
        dto.setTotalRegisteredStudents(insideCount + outsideCount);
        dto.setCurrentlyInsideCount(insideCount);
        dto.setCurrentlyOutsideCount(outsideCount);
        dto.setEntriesOnDate(campusLogRepository.countByEntryTimeBetween(start, end));
        dto.setExitsOnDate(campusLogRepository.countByExitTimeBetween(start, end));
        return dto;
    }

    private PagedResponse<StudentResponse> getStudentsByStatus(String query, CampusStatus status, Pageable pageable) {
        Page<Student> page = studentRepository.searchStudents(query, status, null, pageable);
        List<StudentResponse> content = page.getContent().stream()
            .map(s -> mapper.toStudentResponse(s, classStudentRepository.findByStudentIdWithClass(s.getId())))
            .toList();
        return new PagedResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
