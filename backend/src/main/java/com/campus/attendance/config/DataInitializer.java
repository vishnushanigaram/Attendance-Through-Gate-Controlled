package com.campus.attendance.config;

import com.campus.attendance.entity.*;
import com.campus.attendance.enums.AttendanceStatus;
import com.campus.attendance.enums.CampusStatus;
import com.campus.attendance.enums.Role;
import com.campus.attendance.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final boolean seedEnabled;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final ClassStudentRepository classStudentRepository;
    private final FacultyAssignmentRepository facultyAssignmentRepository;
    private final CampusLogRepository campusLogRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
        @Value("${app.seed.enabled:true}") boolean seedEnabled,
        UserRepository userRepository,
        StudentRepository studentRepository,
        FacultyRepository facultyRepository,
        SchoolClassRepository schoolClassRepository,
        SubjectRepository subjectRepository,
        ClassStudentRepository classStudentRepository,
        FacultyAssignmentRepository facultyAssignmentRepository,
        CampusLogRepository campusLogRepository,
        AttendanceSessionRepository sessionRepository,
        AttendanceRecordRepository recordRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.seedEnabled = seedEnabled;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.subjectRepository = subjectRepository;
        this.classStudentRepository = classStudentRepository;
        this.facultyAssignmentRepository = facultyAssignmentRepository;
        this.campusLogRepository = campusLogRepository;
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled || userRepository.count() > 0) {
            return;
        }

        // 1. Gate Security Admin
        User admin = createUser("gateadmin", "gateadmin@campus.edu", "Admin@123", "Chief Security Officer", Role.GATE_ADMIN);

        // 2. Classes & Subjects
        SchoolClass cse3a = createClass("CSE-3A", "B.Tech CSE Semester 3 - Section A", "Computer Science", 3, "2026-27");
        SchoolClass ece2b = createClass("ECE-2B", "B.Tech ECE Semester 2 - Section B", "Electronics", 2, "2026-27");

        Subject ds = createSubject("CS301", "Data Structures & Algorithms", cse3a);
        Subject dbms = createSubject("CS302", "Database Management Systems", cse3a);
        Subject signals = createSubject("EC201", "Signals and Systems", ece2b);

        // 3. Faculty
        Faculty profSharma = createFaculty("faculty1", "sharma@campus.edu", "Faculty@123", "Dr. Aarav Sharma", "FAC001", "Computer Science", "Associate Professor");
        Faculty profMehta = createFaculty("faculty2", "mehta@campus.edu", "Faculty@123", "Prof. Priya Mehta", "FAC002", "Electronics", "Assistant Professor");

        assignFaculty(profSharma, cse3a, ds, "2026-27");
        assignFaculty(profSharma, cse3a, dbms, "2026-27");
        assignFaculty(profMehta, ece2b, signals, "2026-27");

        // 4. Students
        Student s1 = createStudent("student1", "rahul@campus.edu", "Student@123", "Rahul Verma", "STU2026001", "Computer Science", 3, CampusStatus.INSIDE, cse3a);
        Student s2 = createStudent("student2", "ananya@campus.edu", "Student@123", "Ananya Rao", "STU2026002", "Computer Science", 3, CampusStatus.INSIDE, cse3a);
        Student s3 = createStudent("student3", "karthik@campus.edu", "Student@123", "Karthik Nair", "STU2026003", "Computer Science", 3, CampusStatus.OUTSIDE, cse3a);
        Student s4 = createStudent("student4", "sneha@campus.edu", "Student@123", "Sneha Patel", "STU2026004", "Computer Science", 3, CampusStatus.OUTSIDE, cse3a);
        Student s5 = createStudent("student5", "rohan@campus.edu", "Student@123", "Rohan Gupta", "STU2026005", "Electronics", 2, CampusStatus.INSIDE, ece2b);

        // 5. Realistic Gate Logs (s1, s2, s5 currently INSIDE; s3 exited earlier; s4 never entered today)
        LocalDateTime todayMorning = LocalDate.now().atTime(8, 45);
        createGateLog(s1, todayMorning, null, admin, null, "Morning gate check-in");
        createGateLog(s2, todayMorning.plusMinutes(10), null, admin, null, "Morning gate check-in");
        createGateLog(s5, todayMorning.plusMinutes(20), null, admin, null, "Morning gate check-in");
        createGateLog(s3, LocalDate.now().minusDays(1).atTime(9, 0), LocalDate.now().minusDays(1).atTime(16, 30), admin, admin, "Previous day visit");

        // 6. Historical Attendance Sessions (yesterday) so Student dashboard has real computed stats immediately
        LocalDate yesterday = LocalDate.now().minusDays(1);
        AttendanceSession sess1 = createSession(profSharma, cse3a, ds, yesterday, 1, BigDecimal.ONE, "Trees & Traversals");
        createRecord(sess1, s1, AttendanceStatus.PRESENT, CampusStatus.INSIDE);
        createRecord(sess1, s2, AttendanceStatus.PRESENT, CampusStatus.INSIDE);
        createRecord(sess1, s3, AttendanceStatus.ABSENT, CampusStatus.INSIDE);
        createRecord(sess1, s4, AttendanceStatus.ABSENT, CampusStatus.OUTSIDE);

        AttendanceSession sess2 = createSession(profSharma, cse3a, dbms, yesterday, 1, BigDecimal.ONE, "ER Modeling & Normalization");
        createRecord(sess2, s1, AttendanceStatus.PRESENT, CampusStatus.INSIDE);
        createRecord(sess2, s2, AttendanceStatus.ABSENT, CampusStatus.INSIDE);
        createRecord(sess2, s3, AttendanceStatus.PRESENT, CampusStatus.INSIDE);
        createRecord(sess2, s4, AttendanceStatus.ABSENT, CampusStatus.OUTSIDE);
    }

    private User createUser(String username, String email, String rawPassword, String fullName, Role role) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setFullName(fullName);
        u.setRole(role);
        u.setActive(true);
        return userRepository.save(u);
    }

    private SchoolClass createClass(String code, String name, String dept, int sem, String year) {
        SchoolClass c = new SchoolClass();
        c.setClassCode(code);
        c.setName(name);
        c.setDepartment(dept);
        c.setSemester(sem);
        c.setAcademicYear(year);
        return schoolClassRepository.save(c);
    }

    private Subject createSubject(String code, String name, SchoolClass sc) {
        Subject sub = new Subject();
        sub.setSubjectCode(code);
        sub.setName(name);
        sub.setSchoolClass(sc);
        return subjectRepository.save(sub);
    }

    private Faculty createFaculty(String username, String email, String pass, String fullName, String code, String dept, String designation) {
        User u = createUser(username, email, pass, fullName, Role.FACULTY);
        Faculty f = new Faculty();
        f.setUser(u);
        f.setFacultyCode(code);
        f.setDepartment(dept);
        f.setDesignation(designation);
        return facultyRepository.save(f);
    }

    private void assignFaculty(Faculty f, SchoolClass sc, Subject sub, String year) {
        FacultyAssignment fa = new FacultyAssignment();
        fa.setFaculty(f);
        fa.setSchoolClass(sc);
        fa.setSubject(sub);
        fa.setAcademicYear(year);
        facultyAssignmentRepository.save(fa);
    }

    private Student createStudent(String username, String email, String pass, String fullName, String code, String dept, int sem, CampusStatus status, SchoolClass sc) {
        User u = createUser(username, email, pass, fullName, Role.STUDENT);
        Student s = new Student();
        s.setUser(u);
        s.setStudentCode(code);
        s.setDepartment(dept);
        s.setSemester(sem);
        s.setCampusStatus(status);
        s.setLastGateActivityAt(status == CampusStatus.INSIDE ? LocalDateTime.now() : LocalDateTime.now().minusDays(1));
        Student saved = studentRepository.save(s);

        ClassStudent cs = new ClassStudent();
        cs.setSchoolClass(sc);
        cs.setStudent(saved);
        classStudentRepository.save(cs);
        return saved;
    }

    private void createGateLog(Student s, LocalDateTime entry, LocalDateTime exit, User entryAdmin, User exitAdmin, String remarks) {
        CampusLog log = new CampusLog();
        log.setStudent(s);
        log.setEntryTime(entry);
        log.setExitTime(exit);
        log.setEntryAdmin(entryAdmin);
        log.setExitAdmin(exitAdmin);
        log.setRemarks(remarks);
        campusLogRepository.save(log);
    }

    private AttendanceSession createSession(Faculty f, SchoolClass sc, Subject sub, LocalDate date, int slot, BigDecimal hours, String topic) {
        AttendanceSession sess = new AttendanceSession();
        sess.setFaculty(f);
        sess.setSchoolClass(sc);
        sess.setSubject(sub);
        sess.setSessionDate(date);
        sess.setSessionSlot(slot);
        sess.setDurationHours(hours);
        sess.setTopic(topic);
        return sessionRepository.save(sess);
    }

    private void createRecord(AttendanceSession sess, Student s, AttendanceStatus status, CampusStatus campusStatus) {
        AttendanceRecord rec = new AttendanceRecord();
        rec.setSession(sess);
        rec.setStudent(s);
        rec.setStatus(status);
        rec.setCampusStatusAtMarking(campusStatus);
        recordRepository.save(rec);
    }
}
