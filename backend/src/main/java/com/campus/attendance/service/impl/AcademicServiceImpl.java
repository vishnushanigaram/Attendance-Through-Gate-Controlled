package com.campus.attendance.service.impl;

import com.campus.attendance.dto.academic.*;
import com.campus.attendance.entity.*;
import com.campus.attendance.enums.Role;
import com.campus.attendance.exception.BusinessRuleException;
import com.campus.attendance.exception.ConflictException;
import com.campus.attendance.exception.ResourceNotFoundException;
import com.campus.attendance.mapper.AttendanceMapper;
import com.campus.attendance.repository.*;
import com.campus.attendance.service.AcademicService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AcademicServiceImpl implements AcademicService {

    private final UserRepository userRepository;
    private final FacultyRepository facultyRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;
    private final ClassStudentRepository classStudentRepository;
    private final FacultyAssignmentRepository facultyAssignmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AttendanceMapper mapper;

    public AcademicServiceImpl(
        UserRepository userRepository,
        FacultyRepository facultyRepository,
        SchoolClassRepository schoolClassRepository,
        SubjectRepository subjectRepository,
        StudentRepository studentRepository,
        ClassStudentRepository classStudentRepository,
        FacultyAssignmentRepository facultyAssignmentRepository,
        PasswordEncoder passwordEncoder,
        AttendanceMapper mapper
    ) {
        this.userRepository = userRepository;
        this.facultyRepository = facultyRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
        this.classStudentRepository = classStudentRepository;
        this.facultyAssignmentRepository = facultyAssignmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacultyResponse> getAllFaculty() {
        return facultyRepository.findAllActiveWithUser().stream()
            .map(mapper::toFacultyResponse)
            .toList();
    }

    @Override
    @Transactional
    public FacultyResponse createFaculty(FacultyRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim();
        String code = request.getFacultyCode().trim().toUpperCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Username '" + username + "' already exists.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email '" + email + "' already exists.");
        }
        if (facultyRepository.existsByFacultyCodeIgnoreCase(code)) {
            throw new ConflictException("Faculty code '" + code + "' already exists.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole(Role.FACULTY);
        user.setActive(true);
        User savedUser = userRepository.save(user);

        Faculty faculty = new Faculty();
        faculty.setUser(savedUser);
        faculty.setFacultyCode(code);
        faculty.setDepartment(request.getDepartment().trim());
        faculty.setDesignation(request.getDesignation().trim());
        faculty.setPhone(request.getPhone());

        return mapper.toFacultyResponse(facultyRepository.save(faculty));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassResponse> getAllClasses() {
        return schoolClassRepository.findAll().stream()
            .map(mapper::toClassResponse)
            .toList();
    }

    @Override
    @Transactional
    public ClassResponse createClass(ClassRequest request) {
        String code = request.getClassCode().trim().toUpperCase();
        if (schoolClassRepository.existsByClassCodeIgnoreCase(code)) {
            throw new ConflictException("Class code '" + code + "' already exists.");
        }
        SchoolClass sc = new SchoolClass();
        sc.setClassCode(code);
        sc.setName(request.getName().trim());
        sc.setDepartment(request.getDepartment().trim());
        sc.setSemester(request.getSemester());
        sc.setAcademicYear(request.getAcademicYear().trim());
        return mapper.toClassResponse(schoolClassRepository.save(sc));
    }

    @Override
    @Transactional
    public void enrollStudentInClass(Long classId, Long studentId) {
        SchoolClass sc = schoolClassRepository.findById(classId)
            .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + classId));
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        if (classStudentRepository.existsBySchoolClassIdAndStudentId(classId, studentId)) {
            throw new ConflictException("Student is already enrolled in class " + sc.getClassCode());
        }
        ClassStudent enrollment = new ClassStudent();
        enrollment.setSchoolClass(sc);
        enrollment.setStudent(student);
        classStudentRepository.save(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubjectResponse> getSubjects(Long classId) {
        List<Subject> subjects = classId != null
            ? subjectRepository.findBySchoolClassIdOrderBySubjectCodeAsc(classId)
            : subjectRepository.findAllWithClass();
        return subjects.stream().map(mapper::toSubjectResponse).toList();
    }

    @Override
    @Transactional
    public SubjectResponse createSubject(SubjectRequest request) {
        String code = request.getSubjectCode().trim().toUpperCase();
        if (subjectRepository.existsBySubjectCodeIgnoreCase(code)) {
            throw new ConflictException("Subject code '" + code + "' already exists.");
        }
        SchoolClass sc = schoolClassRepository.findById(request.getClassId())
            .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + request.getClassId()));

        Subject subject = new Subject();
        subject.setSubjectCode(code);
        subject.setName(request.getName().trim());
        subject.setSchoolClass(sc);
        return mapper.toSubjectResponse(subjectRepository.save(subject));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAllAssignments() {
        return facultyAssignmentRepository.findAllWithDetails().stream()
            .map(mapper::toAssignmentResponse)
            .toList();
    }

    @Override
    @Transactional
    public AssignmentResponse createAssignment(AssignmentRequest request) {
        Faculty faculty = facultyRepository.findById(request.getFacultyId())
            .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + request.getFacultyId()));
        SchoolClass sc = schoolClassRepository.findById(request.getClassId())
            .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + request.getClassId()));
        Subject subject = subjectRepository.findById(request.getSubjectId())
            .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + request.getSubjectId()));

        if (!subject.getSchoolClass().getId().equals(sc.getId())) {
            throw new BusinessRuleException("Subject " + subject.getSubjectCode() + " does not belong to class " + sc.getClassCode());
        }
        if (facultyAssignmentRepository.existsByFacultyIdAndSchoolClassIdAndSubjectId(
            faculty.getId(), sc.getId(), subject.getId()
        )) {
            throw new ConflictException("Faculty is already assigned to this class and subject.");
        }

        FacultyAssignment assignment = new FacultyAssignment();
        assignment.setFaculty(faculty);
        assignment.setSchoolClass(sc);
        assignment.setSubject(subject);
        assignment.setAcademicYear(request.getAcademicYear().trim());

        return mapper.toAssignmentResponse(facultyAssignmentRepository.save(assignment));
    }
}
