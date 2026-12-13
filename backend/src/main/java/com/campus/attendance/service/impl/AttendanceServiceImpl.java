package com.campus.attendance.service.impl;

import com.campus.attendance.dto.academic.AssignmentResponse;
import com.campus.attendance.dto.attendance.*;
import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.entity.*;
import com.campus.attendance.enums.AttendanceStatus;
import com.campus.attendance.enums.CampusStatus;
import com.campus.attendance.enums.Role;
import com.campus.attendance.exception.BusinessRuleException;
import com.campus.attendance.exception.ConflictException;
import com.campus.attendance.exception.ResourceNotFoundException;
import com.campus.attendance.exception.UnauthorizedActionException;
import com.campus.attendance.mapper.AttendanceMapper;
import com.campus.attendance.repository.*;
import com.campus.attendance.service.AttendanceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final UserRepository userRepository;
    private final FacultyRepository facultyRepository;
    private final FacultyAssignmentRepository facultyAssignmentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final ClassStudentRepository classStudentRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final CampusLogRepository campusLogRepository;
    private final AttendanceMapper mapper;

    public AttendanceServiceImpl(
        UserRepository userRepository,
        FacultyRepository facultyRepository,
        FacultyAssignmentRepository facultyAssignmentRepository,
        SchoolClassRepository schoolClassRepository,
        SubjectRepository subjectRepository,
        ClassStudentRepository classStudentRepository,
        AttendanceSessionRepository sessionRepository,
        AttendanceRecordRepository recordRepository,
        CampusLogRepository campusLogRepository,
        AttendanceMapper mapper
    ) {
        this.userRepository = userRepository;
        this.facultyRepository = facultyRepository;
        this.facultyAssignmentRepository = facultyAssignmentRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.subjectRepository = subjectRepository;
        this.classStudentRepository = classStudentRepository;
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.campusLogRepository = campusLogRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAssignedClasses(String facultyUsername) {
        Faculty faculty = getFacultyByUsername(facultyUsername);
        return facultyAssignmentRepository.findByFacultyIdWithDetails(faculty.getId())
            .stream()
            .map(mapper::toAssignmentResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassStudentEligibilityDto> getClassStudentsWithEligibility(Long classId, String facultyUsername) {
        Faculty faculty = getFacultyByUsername(facultyUsername);
        if (!facultyAssignmentRepository.existsByFacultyIdAndSchoolClassId(faculty.getId(), classId)) {
            throw new UnauthorizedActionException("You are not assigned to class ID: " + classId);
        }
        return classStudentRepository.findActiveByClassId(classId).stream()
            .map(cs -> mapper.toEligibilityDto(cs.getStudent()))
            .toList();
    }

    @Override
    @Transactional
    public AttendanceSessionResponse submitAttendanceSession(AttendanceSessionCreateRequest request, String facultyUsername) {
        Faculty faculty = getFacultyByUsername(facultyUsername);

        if (!facultyAssignmentRepository.existsByFacultyIdAndSchoolClassIdAndSubjectId(
            faculty.getId(), request.getClassId(), request.getSubjectId()
        )) {
            throw new UnauthorizedActionException("You are not assigned to teach this class and subject.");
        }

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
            .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + request.getClassId()));
        Subject subject = subjectRepository.findById(request.getSubjectId())
            .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + request.getSubjectId()));

        if (!subject.getSchoolClass().getId().equals(schoolClass.getId())) {
            throw new BusinessRuleException("Subject does not belong to the selected class.");
        }

        int slot = request.getSessionSlot() != null ? request.getSessionSlot() : 1;
        if (sessionRepository.existsBySchoolClassIdAndSubjectIdAndSessionDateAndSessionSlot(
            schoolClass.getId(), subject.getId(), request.getSessionDate(), slot
        )) {
            throw new ConflictException(
                "Attendance already submitted for " + schoolClass.getClassCode()
                    + " / " + subject.getSubjectCode()
                    + " on " + request.getSessionDate() + " (Slot " + slot + "). Use the correction endpoint to update it."
            );
        }

        Map<Long, Student> enrolledStudents = classStudentRepository.findActiveByClassId(schoolClass.getId())
            .stream()
            .map(ClassStudent::getStudent)
            .collect(Collectors.toMap(Student::getId, Function.identity()));

        if (enrolledStudents.isEmpty()) {
            throw new BusinessRuleException("No active students are enrolled in class " + schoolClass.getClassCode());
        }

        AttendanceSession session = new AttendanceSession();
        session.setFaculty(faculty);
        session.setSchoolClass(schoolClass);
        session.setSubject(subject);
        session.setSessionDate(request.getSessionDate());
        session.setSessionSlot(slot);
        session.setDurationHours(request.getDurationHours() != null ? request.getDurationHours() : BigDecimal.ONE);
        session.setTopic(request.getTopic());
        AttendanceSession savedSession = sessionRepository.save(session);

        Set<Long> seenStudentIds = new HashSet<>();
        List<AttendanceRecord> savedRecords = new ArrayList<>();

        for (AttendanceRecordRequest item : request.getRecords()) {
            if (!seenStudentIds.add(item.getStudentId())) {
                throw new BusinessRuleException("Duplicate student ID in attendance submission: " + item.getStudentId());
            }
            Student student = enrolledStudents.get(item.getStudentId());
            if (student == null) {
                throw new BusinessRuleException("Student ID " + item.getStudentId() + " is not enrolled in class " + schoolClass.getClassCode());
            }

            // Core gate-controlled rule enforced strictly in backend
            if (item.getStatus() == AttendanceStatus.PRESENT && student.getCampusStatus() != CampusStatus.INSIDE) {
                throw new BusinessRuleException(
                    "Student " + student.getStudentCode() + " (" + student.getUser().getFullName()
                        + ") is currently OUTSIDE campus and cannot be marked PRESENT."
                );
            }

            AttendanceRecord record = new AttendanceRecord();
            record.setSession(savedSession);
            record.setStudent(student);
            record.setStatus(item.getStatus());
            record.setCampusStatusAtMarking(student.getCampusStatus());
            savedRecords.add(record);
        }

        List<AttendanceRecord> persistedRecords = recordRepository.saveAll(savedRecords);
        return mapper.toAttendanceSessionResponse(savedSession, persistedRecords);
    }

    @Override
    @Transactional
    public AttendanceSessionResponse correctAttendanceSession(
        Long sessionId,
        AttendanceCorrectionRequest request,
        String username
    ) {
        User actor = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        AttendanceSession session = sessionRepository.findByIdWithDetails(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance session not found: " + sessionId));

        boolean isOwnerFaculty = actor.getRole() == Role.FACULTY
            && session.getFaculty().getUser().getId().equals(actor.getId());
        boolean isGateAdmin = actor.getRole() == Role.GATE_ADMIN;

        if (!isOwnerFaculty && !isGateAdmin) {
            throw new UnauthorizedActionException("You are not authorized to correct this attendance session.");
        }

        List<AttendanceRecord> existingRecords = recordRepository.findBySessionIdWithStudent(sessionId);
        Map<Long, AttendanceRecord> recordByStudentId = existingRecords.stream()
            .collect(Collectors.toMap(r -> r.getStudent().getId(), Function.identity()));

        for (AttendanceRecordRequest update : request.getRecords()) {
            AttendanceRecord record = recordByStudentId.get(update.getStudentId());
            if (record == null) {
                throw new BusinessRuleException("Student ID " + update.getStudentId() + " is not part of session " + sessionId);
            }
            if (update.getStatus() == AttendanceStatus.PRESENT) {
                boolean wasInsideAtSubmission = record.getCampusStatusAtMarking() == CampusStatus.INSIDE;
                boolean coveredByGateLog = campusLogRepository.existsLogCoveringTimestamp(
                    record.getStudent().getId(),
                    session.getSubmittedAt()
                );
                if (!wasInsideAtSubmission && !coveredByGateLog) {
                    throw new BusinessRuleException(
                        "Cannot correct student " + record.getStudent().getStudentCode()
                            + " to PRESENT because no valid campus gate entry existed for this session."
                    );
                }
            }
            record.setStatus(update.getStatus());
        }

        session.setLastCorrectedBy(actor);
        session.setCorrectionReason(request.getCorrectionReason().trim());
        sessionRepository.save(session);
        List<AttendanceRecord> updatedRecords = recordRepository.saveAll(existingRecords);
        return mapper.toAttendanceSessionResponse(session, updatedRecords);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AttendanceSessionResponse> getSessions(
        String username, Long classId, Long subjectId, LocalDate fromDate, LocalDate toDate, Pageable pageable
    ) {
        User user = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Long facultyIdFilter = null;
        if (user.getRole() == Role.FACULTY) {
            Faculty faculty = getFacultyByUsername(username);
            facultyIdFilter = faculty.getId();
        }

        Page<AttendanceSession> page = sessionRepository.searchSessions(
            facultyIdFilter, classId, subjectId, fromDate, toDate, pageable
        );

        List<AttendanceSessionResponse> content = page.getContent().stream()
            .map(s -> mapper.toAttendanceSessionResponse(s, recordRepository.findBySessionIdWithStudent(s.getId())))
            .toList();

        return new PagedResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceSessionResponse getSessionById(Long sessionId, String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        AttendanceSession session = sessionRepository.findByIdWithDetails(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance session not found: " + sessionId));

        if (user.getRole() == Role.FACULTY && !session.getFaculty().getUser().getId().equals(user.getId())) {
            throw new UnauthorizedActionException("You can only view your own attendance sessions.");
        }

        List<AttendanceRecord> records = recordRepository.findBySessionIdWithStudent(sessionId);
        return mapper.toAttendanceSessionResponse(session, records);
    }

    private Faculty getFacultyByUsername(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return facultyRepository.findByUserId(user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found for user: " + username));
    }
}
