package com.campus.attendance.service;

import com.campus.attendance.dto.report.StudentDashboardResponse;
import com.campus.attendance.entity.*;
import com.campus.attendance.enums.AttendanceStatus;
import com.campus.attendance.enums.CampusStatus;
import com.campus.attendance.mapper.AttendanceMapper;
import com.campus.attendance.repository.AttendanceRecordRepository;
import com.campus.attendance.repository.ClassStudentRepository;
import com.campus.attendance.repository.StudentRepository;
import com.campus.attendance.repository.UserRepository;
import com.campus.attendance.service.impl.StudentPortalServiceImpl;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentPortalServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private ClassStudentRepository classStudentRepository;
    @Mock private AttendanceRecordRepository recordRepository;

    private StudentPortalServiceImpl portalService;
    private User studentUser;
    private Student student;
    private SchoolClass schoolClass;
    private Faculty faculty;
    private Subject ds;
    private Subject dbms;

    @BeforeEach
    void setUp() {
        portalService = new StudentPortalServiceImpl(
            userRepository,
            studentRepository,
            classStudentRepository,
            recordRepository,
            new AttendanceMapper()
        );

        studentUser = new User();
        studentUser.setId(20L);
        studentUser.setUsername("student1");
        studentUser.setFullName("Rahul Verma");
        studentUser.setEmail("rahul@campus.edu");

        student = new Student();
        student.setId(10L);
        student.setUser(studentUser);
        student.setStudentCode("STU2026001");
        student.setDepartment("Computer Science");
        student.setSemester(3);
        student.setCampusStatus(CampusStatus.INSIDE);

        schoolClass = new SchoolClass();
        schoolClass.setId(1L);
        schoolClass.setClassCode("CSE-3A");
        schoolClass.setName("B.Tech CSE Sem 3 A");

        User fUser = new User();
        fUser.setFullName("Dr. Aarav Sharma");
        faculty = new Faculty();
        faculty.setUser(fUser);

        ds = new Subject();
        ds.setId(1L);
        ds.setSubjectCode("CS301");
        ds.setName("Data Structures");

        dbms = new Subject();
        dbms.setId(2L);
        dbms.setSubjectCode("CS302");
        dbms.setName("DBMS");
    }

    @Test
    void getMyDashboard_calculatesHoursAndPercentageAccurately() {
        // 16 present hours out of 20 total hours => 80.0%
        AttendanceRecord rec1 = buildRecord(ds, new BigDecimal("10.00"), AttendanceStatus.PRESENT);
        AttendanceRecord rec2 = buildRecord(dbms, new BigDecimal("6.00"), AttendanceStatus.PRESENT);
        AttendanceRecord rec3 = buildRecord(dbms, new BigDecimal("4.00"), AttendanceStatus.ABSENT);

        when(userRepository.findByUsernameIgnoreCase("student1")).thenReturn(Optional.of(studentUser));
        when(studentRepository.findByUserId(20L)).thenReturn(Optional.of(student));
        when(classStudentRepository.findByStudentIdWithClass(10L)).thenReturn(List.of());
        when(recordRepository.findAllByStudentIdWithSession(10L)).thenReturn(List.of(rec1, rec2, rec3));

        StudentDashboardResponse dash = portalService.getMyDashboard("student1");

        assertEquals(new BigDecimal("20.00"), dash.getTotalHours());
        assertEquals(new BigDecimal("16.00"), dash.getPresentHours());
        assertEquals(new BigDecimal("4.00"), dash.getAbsentHours());
        assertEquals(80.0, dash.getAttendancePercentage());
        assertEquals(2, dash.getSubjectSummaries().size());
    }

    @Test
    void getMyDashboard_noSessionsYet_returnsZeroPercentage() {
        when(userRepository.findByUsernameIgnoreCase("student1")).thenReturn(Optional.of(studentUser));
        when(studentRepository.findByUserId(20L)).thenReturn(Optional.of(student));
        when(classStudentRepository.findByStudentIdWithClass(10L)).thenReturn(List.of());
        when(recordRepository.findAllByStudentIdWithSession(10L)).thenReturn(List.of());

        StudentDashboardResponse dash = portalService.getMyDashboard("student1");

        assertEquals(BigDecimal.ZERO, dash.getTotalHours());
        assertEquals(0.0, dash.getAttendancePercentage());
    }

    private AttendanceRecord buildRecord(Subject subject, BigDecimal duration, AttendanceStatus status) {
        AttendanceSession session = new AttendanceSession();
        session.setId(1L);
        session.setSchoolClass(schoolClass);
        session.setSubject(subject);
        session.setFaculty(faculty);
        session.setSessionDate(LocalDate.now());
        session.setSessionSlot(1);
        session.setDurationHours(duration);

        AttendanceRecord rec = new AttendanceRecord();
        rec.setId(1L);
        rec.setSession(session);
        rec.setStudent(student);
        rec.setStatus(status);
        rec.setCampusStatusAtMarking(CampusStatus.INSIDE);
        return rec;
    }
}
