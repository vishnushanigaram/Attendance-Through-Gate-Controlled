package com.campus.attendance.service;

import com.campus.attendance.dto.gate.CampusLogResponse;
import com.campus.attendance.dto.gate.GateActionRequest;
import com.campus.attendance.entity.CampusLog;
import com.campus.attendance.entity.Student;
import com.campus.attendance.entity.User;
import com.campus.attendance.enums.CampusStatus;
import com.campus.attendance.enums.Role;
import com.campus.attendance.exception.ConflictException;
import com.campus.attendance.exception.ResourceNotFoundException;
import com.campus.attendance.mapper.AttendanceMapper;
import com.campus.attendance.repository.CampusLogRepository;
import com.campus.attendance.repository.ClassStudentRepository;
import com.campus.attendance.repository.StudentRepository;
import com.campus.attendance.repository.UserRepository;
import com.campus.attendance.service.impl.GateServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GateServiceImplTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private CampusLogRepository campusLogRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ClassStudentRepository classStudentRepository;

    private GateServiceImpl gateService;

    private User adminUser;
    private Student student;

    @BeforeEach
    void setUp() {
        gateService = new GateServiceImpl(
            studentRepository,
            campusLogRepository,
            userRepository,
            classStudentRepository,
            new AttendanceMapper()
        );

        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("gateadmin");
        adminUser.setFullName("Chief Security Officer");
        adminUser.setRole(Role.GATE_ADMIN);

        User studentUser = new User();
        studentUser.setId(2L);
        studentUser.setUsername("student1");
        studentUser.setFullName("Rahul Verma");
        studentUser.setRole(Role.STUDENT);
        studentUser.setActive(true);

        student = new Student();
        student.setId(10L);
        student.setUser(studentUser);
        student.setStudentCode("STU2026001");
        student.setDepartment("Computer Science");
        student.setSemester(3);
        student.setCampusStatus(CampusStatus.OUTSIDE);
    }

    @Test
    void recordEntry_whenStudentOutside_setsStatusInsideAndSavesLog() {
        GateActionRequest req = new GateActionRequest();
        req.setStudentCode("STU2026001");
        req.setRemarks("Main gate");

        when(userRepository.findByUsernameIgnoreCase("gateadmin")).thenReturn(Optional.of(adminUser));
        when(studentRepository.findByStudentCodeForUpdate("STU2026001")).thenReturn(Optional.of(student));
        when(campusLogRepository.save(any(CampusLog.class))).thenAnswer(inv -> {
            CampusLog log = inv.getArgument(0);
            log.setId(100L);
            return log;
        });

        CampusLogResponse response = gateService.recordEntry(req, "gateadmin");

        assertEquals(CampusStatus.INSIDE, student.getCampusStatus());
        assertEquals(CampusStatus.INSIDE, response.getCurrentCampusStatus());
        assertNotNull(response.getEntryTime());
        assertNull(response.getExitTime());
        verify(studentRepository).save(student);
    }

    @Test
    void recordEntry_whenAlreadyInside_throwsConflictException() {
        student.setCampusStatus(CampusStatus.INSIDE);
        GateActionRequest req = new GateActionRequest();
        req.setStudentCode("STU2026001");

        when(userRepository.findByUsernameIgnoreCase("gateadmin")).thenReturn(Optional.of(adminUser));
        when(studentRepository.findByStudentCodeForUpdate("STU2026001")).thenReturn(Optional.of(student));

        assertThrows(ConflictException.class, () -> gateService.recordEntry(req, "gateadmin"));
        verify(campusLogRepository, never()).save(any());
    }

    @Test
    void recordExit_whenStudentInside_setsStatusOutsideAndClosesLog() {
        student.setCampusStatus(CampusStatus.INSIDE);
        CampusLog openLog = new CampusLog();
        openLog.setId(100L);
        openLog.setStudent(student);
        openLog.setEntryTime(LocalDateTime.now().minusHours(2));
        openLog.setEntryAdmin(adminUser);

        GateActionRequest req = new GateActionRequest();
        req.setStudentCode("STU2026001");

        when(userRepository.findByUsernameIgnoreCase("gateadmin")).thenReturn(Optional.of(adminUser));
        when(studentRepository.findByStudentCodeForUpdate("STU2026001")).thenReturn(Optional.of(student));
        when(campusLogRepository.findFirstByStudentIdAndExitTimeIsNullOrderByEntryTimeDesc(10L))
            .thenReturn(Optional.of(openLog));
        when(campusLogRepository.save(any(CampusLog.class))).thenAnswer(inv -> inv.getArgument(0));

        CampusLogResponse response = gateService.recordExit(req, "gateadmin");

        assertEquals(CampusStatus.OUTSIDE, student.getCampusStatus());
        assertNotNull(response.getExitTime());
        assertEquals("Chief Security Officer", response.getExitAdminName());
    }

    @Test
    void recordExit_whenAlreadyOutside_throwsConflictException() {
        student.setCampusStatus(CampusStatus.OUTSIDE);
        GateActionRequest req = new GateActionRequest();
        req.setStudentCode("STU2026001");

        when(userRepository.findByUsernameIgnoreCase("gateadmin")).thenReturn(Optional.of(adminUser));
        when(studentRepository.findByStudentCodeForUpdate("STU2026001")).thenReturn(Optional.of(student));

        assertThrows(ConflictException.class, () -> gateService.recordExit(req, "gateadmin"));
        verify(campusLogRepository, never()).save(any());
    }

    @Test
    void recordEntry_whenStudentMissing_throwsNotFound() {
        GateActionRequest req = new GateActionRequest();
        req.setStudentCode("UNKNOWN");

        when(userRepository.findByUsernameIgnoreCase("gateadmin")).thenReturn(Optional.of(adminUser));
        when(studentRepository.findByStudentCodeForUpdate("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> gateService.recordEntry(req, "gateadmin"));
    }
}
