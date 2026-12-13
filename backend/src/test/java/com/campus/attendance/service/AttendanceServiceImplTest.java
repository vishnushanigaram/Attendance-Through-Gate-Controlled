package com.campus.attendance.service;

import com.campus.attendance.dto.attendance.AttendanceCorrectionRequest;
import com.campus.attendance.dto.attendance.AttendanceRecordRequest;
import com.campus.attendance.dto.attendance.AttendanceSessionCreateRequest;
import com.campus.attendance.dto.attendance.AttendanceSessionResponse;
import com.campus.attendance.entity.*;
import com.campus.attendance.enums.AttendanceStatus;
import com.campus.attendance.enums.CampusStatus;
import com.campus.attendance.enums.Role;
import com.campus.attendance.exception.BusinessRuleException;
import com.campus.attendance.exception.ConflictException;
import com.campus.attendance.exception.UnauthorizedActionException;
import com.campus.attendance.mapper.AttendanceMapper;
import com.campus.attendance.repository.*;
import com.campus.attendance.service.impl.AttendanceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private FacultyRepository facultyRepository;
    @Mock private FacultyAssignmentRepository facultyAssignmentRepository;
    @Mock private SchoolClassRepository schoolClassRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private ClassStudentRepository classStudentRepository;
    @Mock private AttendanceSessionRepository sessionRepository;
    @Mock private AttendanceRecordRepository recordRepository;
    @Mock private CampusLogRepository campusLogRepository;

    private AttendanceServiceImpl attendanceService;

    private User facultyUser;
    private Faculty faculty;
    private SchoolClass schoolClass;
    private Subject subject;
    private Student insideStudent;
    private Student outsideStudent;

    @BeforeEach
    void setUp() {
        attendanceService = new AttendanceServiceImpl(
            userRepository,
            facultyRepository,
            facultyAssignmentRepository,
            schoolClassRepository,
            subjectRepository,
            classStudentRepository,
            sessionRepository,
            recordRepository,
            campusLogRepository,
            new AttendanceMapper()
        );

        facultyUser = new User();
        facultyUser.setId(5L);
        facultyUser.setUsername("faculty1");
        facultyUser.setFullName("Dr. Aarav Sharma");
        facultyUser.setRole(Role.FACULTY);

        faculty = new Faculty();
        faculty.setId(1L);
        faculty.setUser(facultyUser);
        faculty.setFacultyCode("FAC001");

        schoolClass = new SchoolClass();
        schoolClass.setId(1L);
        schoolClass.setClassCode("CSE-3A");
        schoolClass.setName("CSE Sem 3 A");

        subject = new Subject();
        subject.setId(1L);
        subject.setSubjectCode("CS301");
        subject.setName("Data Structures");
        subject.setSchoolClass(schoolClass);

        insideStudent = buildStudent(10L, "STU001", "Rahul", CampusStatus.INSIDE);
        outsideStudent = buildStudent(11L, "STU002", "Karthik", CampusStatus.OUTSIDE);
    }

    private Student buildStudent(Long id, String code, String name, CampusStatus status) {
        User u = new User();
        u.setId(id + 100);
        u.setFullName(name);
        u.setActive(true);
        Student s = new Student();
        s.setId(id);
        s.setStudentCode(code);
        s.setUser(u);
        s.setCampusStatus(status);
        return s;
    }

    private ClassStudent enroll(Student student) {
        ClassStudent cs = new ClassStudent();
        cs.setSchoolClass(schoolClass);
        cs.setStudent(student);
        return cs;
    }

    @Test
    void submitAttendanceSession_validInsidePresentAndOutsideAbsent_succeeds() {
        AttendanceRecordRequest r1 = new AttendanceRecordRequest();
        r1.setStudentId(10L);
        r1.setStatus(AttendanceStatus.PRESENT);

        AttendanceRecordRequest r2 = new AttendanceRecordRequest();
        r2.setStudentId(11L);
        r2.setStatus(AttendanceStatus.ABSENT);

        AttendanceSessionCreateRequest req = new AttendanceSessionCreateRequest();
        req.setClassId(1L);
        req.setSubjectId(1L);
        req.setSessionDate(LocalDate.now());
        req.setSessionSlot(1);
        req.setDurationHours(BigDecimal.ONE);
        req.setRecords(List.of(r1, r2));

        when(userRepository.findByUsernameIgnoreCase("faculty1")).thenReturn(Optional.of(facultyUser));
        when(facultyRepository.findByUserId(5L)).thenReturn(Optional.of(faculty));
        when(facultyAssignmentRepository.existsByFacultyIdAndSchoolClassIdAndSubjectId(1L, 1L, 1L)).thenReturn(true);
        when(schoolClassRepository.findById(1L)).thenReturn(Optional.of(schoolClass));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(sessionRepository.existsBySchoolClassIdAndSubjectIdAndSessionDateAndSessionSlot(1L, 1L, req.getSessionDate(), 1))
            .thenReturn(false);
        when(classStudentRepository.findActiveByClassId(1L)).thenReturn(List.of(enroll(insideStudent), enroll(outsideStudent)));
        when(sessionRepository.save(any(AttendanceSession.class))).thenAnswer(inv -> {
            AttendanceSession s = inv.getArgument(0);
            s.setId(99L);
            return s;
        });
        when(recordRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        AttendanceSessionResponse resp = attendanceService.submitAttendanceSession(req, "faculty1");

        assertEquals(1L, resp.getPresentCount());
        assertEquals(1L, resp.getAbsentCount());
        assertEquals(2, resp.getRecords().size());
    }

    @Test
    void submitAttendanceSession_markingOutsideStudentPresent_throwsBusinessRuleException() {
        AttendanceRecordRequest r1 = new AttendanceRecordRequest();
        r1.setStudentId(11L); // OUTSIDE student
        r1.setStatus(AttendanceStatus.PRESENT);

        AttendanceSessionCreateRequest req = new AttendanceSessionCreateRequest();
        req.setClassId(1L);
        req.setSubjectId(1L);
        req.setSessionDate(LocalDate.now());
        req.setSessionSlot(1);
        req.setRecords(List.of(r1));

        when(userRepository.findByUsernameIgnoreCase("faculty1")).thenReturn(Optional.of(facultyUser));
        when(facultyRepository.findByUserId(5L)).thenReturn(Optional.of(faculty));
        when(facultyAssignmentRepository.existsByFacultyIdAndSchoolClassIdAndSubjectId(1L, 1L, 1L)).thenReturn(true);
        when(schoolClassRepository.findById(1L)).thenReturn(Optional.of(schoolClass));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(sessionRepository.existsBySchoolClassIdAndSubjectIdAndSessionDateAndSessionSlot(1L, 1L, req.getSessionDate(), 1))
            .thenReturn(false);
        when(classStudentRepository.findActiveByClassId(1L)).thenReturn(List.of(enroll(insideStudent), enroll(outsideStudent)));
        when(sessionRepository.save(any(AttendanceSession.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(BusinessRuleException.class, () -> attendanceService.submitAttendanceSession(req, "faculty1"));
        verify(recordRepository, never()).saveAll(anyList());
    }

    @Test
    void submitAttendanceSession_duplicateSlot_throwsConflictException() {
        AttendanceSessionCreateRequest req = new AttendanceSessionCreateRequest();
        req.setClassId(1L);
        req.setSubjectId(1L);
        req.setSessionDate(LocalDate.now());
        req.setSessionSlot(1);
        req.setRecords(List.of());

        when(userRepository.findByUsernameIgnoreCase("faculty1")).thenReturn(Optional.of(facultyUser));
        when(facultyRepository.findByUserId(5L)).thenReturn(Optional.of(faculty));
        when(facultyAssignmentRepository.existsByFacultyIdAndSchoolClassIdAndSubjectId(1L, 1L, 1L)).thenReturn(true);
        when(schoolClassRepository.findById(1L)).thenReturn(Optional.of(schoolClass));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(sessionRepository.existsBySchoolClassIdAndSubjectIdAndSessionDateAndSessionSlot(1L, 1L, req.getSessionDate(), 1))
            .thenReturn(true);

        assertThrows(ConflictException.class, () -> attendanceService.submitAttendanceSession(req, "faculty1"));
    }

    @Test
    void submitAttendanceSession_unassignedFaculty_throwsUnauthorizedActionException() {
        AttendanceSessionCreateRequest req = new AttendanceSessionCreateRequest();
        req.setClassId(1L);
        req.setSubjectId(1L);
        req.setSessionDate(LocalDate.now());
        req.setRecords(List.of());

        when(userRepository.findByUsernameIgnoreCase("faculty1")).thenReturn(Optional.of(facultyUser));
        when(facultyRepository.findByUserId(5L)).thenReturn(Optional.of(faculty));
        when(facultyAssignmentRepository.existsByFacultyIdAndSchoolClassIdAndSubjectId(1L, 1L, 1L)).thenReturn(false);

        assertThrows(UnauthorizedActionException.class, () -> attendanceService.submitAttendanceSession(req, "faculty1"));
    }

    @Test
    void correctAttendanceSession_outsideStudentWithoutGateLog_throwsBusinessRuleException() {
        AttendanceSession session = new AttendanceSession();
        session.setId(50L);
        session.setFaculty(faculty);
        session.setSchoolClass(schoolClass);
        session.setSubject(subject);
        session.setSessionDate(LocalDate.now());
        session.setDurationHours(BigDecimal.ONE);

        AttendanceRecord outsideRec = new AttendanceRecord();
        outsideRec.setId(1L);
        outsideRec.setSession(session);
        outsideRec.setStudent(outsideStudent);
        outsideRec.setStatus(AttendanceStatus.ABSENT);
        outsideRec.setCampusStatusAtMarking(CampusStatus.OUTSIDE);

        AttendanceRecordRequest update = new AttendanceRecordRequest();
        update.setStudentId(11L);
        update.setStatus(AttendanceStatus.PRESENT);

        AttendanceCorrectionRequest corr = new AttendanceCorrectionRequest();
        corr.setCorrectionReason("Attempt to mark outside student present");
        corr.setRecords(List.of(update));

        when(userRepository.findByUsernameIgnoreCase("faculty1")).thenReturn(Optional.of(facultyUser));
        when(sessionRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(session));
        when(recordRepository.findBySessionIdWithStudent(50L)).thenReturn(List.of(outsideRec));
        when(campusLogRepository.existsLogCoveringTimestamp(eq(11L), any())).thenReturn(false);

        assertThrows(BusinessRuleException.class, () -> attendanceService.correctAttendanceSession(50L, corr, "faculty1"));
    }
}
