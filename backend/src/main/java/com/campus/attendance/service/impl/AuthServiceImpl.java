package com.campus.attendance.service.impl;

import com.campus.attendance.dto.auth.LoginRequest;
import com.campus.attendance.dto.auth.LoginResponse;
import com.campus.attendance.dto.auth.RegisterRequest;
import com.campus.attendance.dto.auth.UserProfileDto;
import com.campus.attendance.entity.ClassStudent;
import com.campus.attendance.entity.Faculty;
import com.campus.attendance.entity.SchoolClass;
import com.campus.attendance.entity.Student;
import com.campus.attendance.entity.User;
import com.campus.attendance.enums.CampusStatus;
import com.campus.attendance.enums.Role;
import com.campus.attendance.exception.BusinessRuleException;
import com.campus.attendance.exception.ConflictException;
import com.campus.attendance.exception.ResourceNotFoundException;
import com.campus.attendance.repository.*;
import com.campus.attendance.security.JwtTokenProvider;
import com.campus.attendance.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final ClassStudentRepository classStudentRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
        AuthenticationManager authenticationManager,
        JwtTokenProvider jwtTokenProvider,
        UserRepository userRepository,
        StudentRepository studentRepository,
        FacultyRepository facultyRepository,
        SchoolClassRepository schoolClassRepository,
        ClassStudentRepository classStudentRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.classStudentRepository = classStudentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail().trim(), request.getPassword())
        );

        String token = jwtTokenProvider.generateToken(authentication);
        UserProfileDto profile = getCurrentUserProfile(authentication.getName());
        return new LoginResponse(token, jwtTokenProvider.getExpirationMs(), profile);
    }

    @Override
    @Transactional
    public UserProfileDto register(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Username '" + username + "' is already taken.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email '" + email + "' is already registered.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole(request.getRole());
        user.setActive(true);
        User savedUser = userRepository.save(user);

        if (request.getRole() == Role.STUDENT) {
            if (!StringUtils.hasText(request.getCode()) || !StringUtils.hasText(request.getDepartment()) || request.getSemester() == null) {
                throw new BusinessRuleException("Student registration requires code, department, and semester.");
            }
            String studentCode = request.getCode().trim().toUpperCase();
            if (studentRepository.existsByStudentCodeIgnoreCase(studentCode)) {
                throw new ConflictException("Student ID '" + studentCode + "' already exists.");
            }
            Student student = new Student();
            student.setUser(savedUser);
            student.setStudentCode(studentCode);
            student.setDepartment(request.getDepartment().trim());
            student.setSemester(request.getSemester());
            student.setPhone(request.getPhone());
            student.setCampusStatus(CampusStatus.OUTSIDE);
            Student savedStudent = studentRepository.save(student);

            if (request.getClassId() != null) {
                SchoolClass sc = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + request.getClassId()));
                ClassStudent enrollment = new ClassStudent();
                enrollment.setSchoolClass(sc);
                enrollment.setStudent(savedStudent);
                classStudentRepository.save(enrollment);
            }
        } else if (request.getRole() == Role.FACULTY) {
            if (!StringUtils.hasText(request.getCode()) || !StringUtils.hasText(request.getDepartment()) || !StringUtils.hasText(request.getDesignation())) {
                throw new BusinessRuleException("Faculty registration requires code, department, and designation.");
            }
            String facultyCode = request.getCode().trim().toUpperCase();
            if (facultyRepository.existsByFacultyCodeIgnoreCase(facultyCode)) {
                throw new ConflictException("Faculty code '" + facultyCode + "' already exists.");
            }
            Faculty faculty = new Faculty();
            faculty.setUser(savedUser);
            faculty.setFacultyCode(facultyCode);
            faculty.setDepartment(request.getDepartment().trim());
            faculty.setDesignation(request.getDesignation().trim());
            faculty.setPhone(request.getPhone());
            facultyRepository.save(faculty);
        }

        return buildProfileDto(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDto getCurrentUserProfile(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return buildProfileDto(user);
    }

    private UserProfileDto buildProfileDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setRole(user.getRole());

        if (user.getRole() == Role.STUDENT) {
            studentRepository.findByUserId(user.getId()).ifPresent(s -> {
                dto.setProfileId(s.getId());
                dto.setCode(s.getStudentCode());
            });
        } else if (user.getRole() == Role.FACULTY) {
            facultyRepository.findByUserId(user.getId()).ifPresent(f -> {
                dto.setProfileId(f.getId());
                dto.setCode(f.getFacultyCode());
            });
        }
        return dto;
    }
}
