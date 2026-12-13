package com.campus.attendance.service.impl;

import com.campus.attendance.dto.common.PagedResponse;
import com.campus.attendance.dto.student.StudentRequest;
import com.campus.attendance.dto.student.StudentResponse;
import com.campus.attendance.entity.ClassStudent;
import com.campus.attendance.entity.SchoolClass;
import com.campus.attendance.entity.Student;
import com.campus.attendance.entity.User;
import com.campus.attendance.enums.CampusStatus;
import com.campus.attendance.enums.Role;
import com.campus.attendance.exception.BusinessRuleException;
import com.campus.attendance.exception.ConflictException;
import com.campus.attendance.exception.ResourceNotFoundException;
import com.campus.attendance.mapper.AttendanceMapper;
import com.campus.attendance.repository.ClassStudentRepository;
import com.campus.attendance.repository.SchoolClassRepository;
import com.campus.attendance.repository.StudentRepository;
import com.campus.attendance.repository.UserRepository;
import com.campus.attendance.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final ClassStudentRepository classStudentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AttendanceMapper mapper;

    public StudentServiceImpl(
        StudentRepository studentRepository,
        UserRepository userRepository,
        SchoolClassRepository schoolClassRepository,
        ClassStudentRepository classStudentRepository,
        PasswordEncoder passwordEncoder,
        AttendanceMapper mapper
    ) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.classStudentRepository = classStudentRepository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> getStudents(String query, CampusStatus campusStatus, Long classId, Pageable pageable) {
        Page<Student> page = studentRepository.searchStudents(query, campusStatus, classId, pageable);
        List<StudentResponse> content = page.getContent().stream()
            .map(s -> mapper.toStudentResponse(s, classStudentRepository.findByStudentIdWithClass(s.getId())))
            .toList();
        return new PagedResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
            .filter(s -> s.getUser().isActive())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return mapper.toStudentResponse(student, classStudentRepository.findByStudentIdWithClass(student.getId()));
    }

    @Override
    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim();
        String studentCode = request.getStudentCode().trim().toUpperCase();

        if (!StringUtils.hasText(request.getPassword()) || request.getPassword().length() < 6) {
            throw new BusinessRuleException("Password must be at least 6 characters when creating a student.");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Username '" + username + "' is already taken.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email '" + email + "' is already registered.");
        }
        if (studentRepository.existsByStudentCodeIgnoreCase(studentCode)) {
            throw new ConflictException("Student ID '" + studentCode + "' already exists.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole(Role.STUDENT);
        user.setActive(true);
        User savedUser = userRepository.save(user);

        Student student = new Student();
        student.setUser(savedUser);
        student.setStudentCode(studentCode);
        student.setDepartment(request.getDepartment().trim());
        student.setSemester(request.getSemester());
        student.setPhone(request.getPhone());
        student.setCampusStatus(CampusStatus.OUTSIDE);
        Student savedStudent = studentRepository.save(student);

        if (request.getClassId() != null) {
            enrollInClass(savedStudent, request.getClassId());
        }

        return mapper.toStudentResponse(savedStudent, classStudentRepository.findByStudentIdWithClass(savedStudent.getId()));
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        User user = student.getUser();

        String newUsername = request.getUsername().trim();
        String newEmail = request.getEmail().trim();
        String newCode = request.getStudentCode().trim().toUpperCase();

        if (!user.getUsername().equalsIgnoreCase(newUsername) && userRepository.existsByUsernameIgnoreCase(newUsername)) {
            throw new ConflictException("Username '" + newUsername + "' is already taken.");
        }
        if (!user.getEmail().equalsIgnoreCase(newEmail) && userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new ConflictException("Email '" + newEmail + "' is already registered.");
        }
        if (!student.getStudentCode().equalsIgnoreCase(newCode) && studentRepository.existsByStudentCodeIgnoreCase(newCode)) {
            throw new ConflictException("Student ID '" + newCode + "' already exists.");
        }

        user.setUsername(newUsername);
        user.setEmail(newEmail);
        user.setFullName(request.getFullName().trim());
        if (StringUtils.hasText(request.getPassword())) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        userRepository.save(user);

        student.setStudentCode(newCode);
        student.setDepartment(request.getDepartment().trim());
        student.setSemester(request.getSemester());
        student.setPhone(request.getPhone());
        Student updated = studentRepository.save(student);

        if (request.getClassId() != null) {
            boolean alreadyInClass = classStudentRepository.existsBySchoolClassIdAndStudentId(request.getClassId(), updated.getId());
            if (!alreadyInClass) {
                classStudentRepository.deleteByStudentId(updated.getId());
                enrollInClass(updated, request.getClassId());
            }
        }

        return mapper.toStudentResponse(updated, classStudentRepository.findByStudentIdWithClass(updated.getId()));
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        // Soft-deactivate preserves historical campus logs and attendance records for audit integrity.
        student.getUser().setActive(false);
        userRepository.save(student.getUser());
    }

    private void enrollInClass(Student student, Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
            .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + classId));
        ClassStudent cs = new ClassStudent();
        cs.setSchoolClass(schoolClass);
        cs.setStudent(student);
        classStudentRepository.save(cs);
    }
}
