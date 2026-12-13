package com.campus.attendance.mapper;

import com.campus.attendance.dto.academic.AssignmentResponse;
import com.campus.attendance.dto.academic.ClassResponse;
import com.campus.attendance.dto.academic.FacultyResponse;
import com.campus.attendance.dto.academic.SubjectResponse;
import com.campus.attendance.dto.attendance.AttendanceRecordResponse;
import com.campus.attendance.dto.attendance.AttendanceSessionResponse;
import com.campus.attendance.dto.attendance.ClassStudentEligibilityDto;
import com.campus.attendance.dto.gate.CampusLogResponse;
import com.campus.attendance.dto.student.StudentResponse;
import com.campus.attendance.entity.*;
import com.campus.attendance.enums.AttendanceStatus;
import com.campus.attendance.enums.CampusStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AttendanceMapper {

    public StudentResponse toStudentResponse(Student student, List<ClassStudent> enrollments) {
        StudentResponse dto = new StudentResponse();
        dto.setId(student.getId());
        dto.setUserId(student.getUser().getId());
        dto.setUsername(student.getUser().getUsername());
        dto.setEmail(student.getUser().getEmail());
        dto.setFullName(student.getUser().getFullName());
        dto.setStudentCode(student.getStudentCode());
        dto.setDepartment(student.getDepartment());
        dto.setSemester(student.getSemester());
        dto.setPhone(student.getPhone());
        dto.setCampusStatus(student.getCampusStatus());
        dto.setLastGateActivityAt(student.getLastGateActivityAt());
        if (enrollments != null && !enrollments.isEmpty()) {
            dto.setEnrolledClasses(
                enrollments.stream()
                    .map(cs -> cs.getSchoolClass().getClassCode() + " - " + cs.getSchoolClass().getName())
                    .toList()
            );
            dto.setPrimaryClassId(enrollments.get(0).getSchoolClass().getId());
        } else {
            dto.setEnrolledClasses(List.of());
        }
        return dto;
    }

    public FacultyResponse toFacultyResponse(Faculty faculty) {
        FacultyResponse dto = new FacultyResponse();
        dto.setId(faculty.getId());
        dto.setUserId(faculty.getUser().getId());
        dto.setUsername(faculty.getUser().getUsername());
        dto.setEmail(faculty.getUser().getEmail());
        dto.setFullName(faculty.getUser().getFullName());
        dto.setFacultyCode(faculty.getFacultyCode());
        dto.setDepartment(faculty.getDepartment());
        dto.setDesignation(faculty.getDesignation());
        dto.setPhone(faculty.getPhone());
        return dto;
    }

    public ClassResponse toClassResponse(SchoolClass sc) {
        ClassResponse dto = new ClassResponse();
        dto.setId(sc.getId());
        dto.setClassCode(sc.getClassCode());
        dto.setName(sc.getName());
        dto.setDepartment(sc.getDepartment());
        dto.setSemester(sc.getSemester());
        dto.setAcademicYear(sc.getAcademicYear());
        return dto;
    }

    public SubjectResponse toSubjectResponse(Subject subject) {
        SubjectResponse dto = new SubjectResponse();
        dto.setId(subject.getId());
        dto.setSubjectCode(subject.getSubjectCode());
        dto.setName(subject.getName());
        dto.setClassId(subject.getSchoolClass().getId());
        dto.setClassCode(subject.getSchoolClass().getClassCode());
        dto.setClassName(subject.getSchoolClass().getName());
        return dto;
    }

    public AssignmentResponse toAssignmentResponse(FacultyAssignment fa) {
        AssignmentResponse dto = new AssignmentResponse();
        dto.setId(fa.getId());
        dto.setFacultyId(fa.getFaculty().getId());
        dto.setFacultyCode(fa.getFaculty().getFacultyCode());
        dto.setFacultyName(fa.getFaculty().getUser().getFullName());
        dto.setClassId(fa.getSchoolClass().getId());
        dto.setClassCode(fa.getSchoolClass().getClassCode());
        dto.setClassName(fa.getSchoolClass().getName());
        dto.setDepartment(fa.getSchoolClass().getDepartment());
        dto.setSemester(fa.getSchoolClass().getSemester());
        dto.setSubjectId(fa.getSubject().getId());
        dto.setSubjectCode(fa.getSubject().getSubjectCode());
        dto.setSubjectName(fa.getSubject().getName());
        dto.setAcademicYear(fa.getAcademicYear());
        return dto;
    }

    public CampusLogResponse toCampusLogResponse(CampusLog log) {
        CampusLogResponse dto = new CampusLogResponse();
        dto.setId(log.getId());
        dto.setStudentId(log.getStudent().getId());
        dto.setStudentCode(log.getStudent().getStudentCode());
        dto.setStudentName(log.getStudent().getUser().getFullName());
        dto.setDepartment(log.getStudent().getDepartment());
        dto.setSemester(log.getStudent().getSemester());
        dto.setCurrentCampusStatus(log.getStudent().getCampusStatus());
        dto.setEntryTime(log.getEntryTime());
        dto.setExitTime(log.getExitTime());
        dto.setEntryAdminName(log.getEntryAdmin().getFullName());
        dto.setExitAdminName(log.getExitAdmin() != null ? log.getExitAdmin().getFullName() : null);
        dto.setRemarks(log.getRemarks());
        return dto;
    }

    public ClassStudentEligibilityDto toEligibilityDto(Student student) {
        ClassStudentEligibilityDto dto = new ClassStudentEligibilityDto();
        dto.setStudentId(student.getId());
        dto.setStudentCode(student.getStudentCode());
        dto.setFullName(student.getUser().getFullName());
        dto.setEmail(student.getUser().getEmail());
        dto.setDepartment(student.getDepartment());
        dto.setSemester(student.getSemester());
        dto.setCampusStatus(student.getCampusStatus());
        dto.setEligibleForPresent(student.getCampusStatus() == CampusStatus.INSIDE);
        return dto;
    }

    public AttendanceRecordResponse toAttendanceRecordResponse(AttendanceRecord record) {
        AttendanceRecordResponse dto = new AttendanceRecordResponse();
        dto.setId(record.getId());
        dto.setSessionId(record.getSession().getId());
        dto.setStudentId(record.getStudent().getId());
        dto.setStudentCode(record.getStudent().getStudentCode());
        dto.setStudentName(record.getStudent().getUser().getFullName());
        dto.setStatus(record.getStatus());
        dto.setCampusStatusAtMarking(record.getCampusStatusAtMarking());
        dto.setSessionDate(record.getSession().getSessionDate());
        dto.setSessionSlot(record.getSession().getSessionSlot());
        dto.setDurationHours(record.getSession().getDurationHours());
        dto.setClassCode(record.getSession().getSchoolClass().getClassCode());
        dto.setSubjectCode(record.getSession().getSubject().getSubjectCode());
        dto.setSubjectName(record.getSession().getSubject().getName());
        dto.setFacultyName(record.getSession().getFaculty().getUser().getFullName());
        dto.setTopic(record.getSession().getTopic());
        return dto;
    }

    public AttendanceSessionResponse toAttendanceSessionResponse(
        AttendanceSession session,
        List<AttendanceRecord> records
    ) {
        AttendanceSessionResponse dto = new AttendanceSessionResponse();
        dto.setId(session.getId());
        dto.setFacultyId(session.getFaculty().getId());
        dto.setFacultyName(session.getFaculty().getUser().getFullName());
        dto.setClassId(session.getSchoolClass().getId());
        dto.setClassCode(session.getSchoolClass().getClassCode());
        dto.setClassName(session.getSchoolClass().getName());
        dto.setSubjectId(session.getSubject().getId());
        dto.setSubjectCode(session.getSubject().getSubjectCode());
        dto.setSubjectName(session.getSubject().getName());
        dto.setSessionDate(session.getSessionDate());
        dto.setSessionSlot(session.getSessionSlot());
        dto.setDurationHours(session.getDurationHours());
        dto.setTopic(session.getTopic());
        dto.setSubmittedAt(session.getSubmittedAt());
        dto.setUpdatedAt(session.getUpdatedAt());
        dto.setLastCorrectedByName(
            session.getLastCorrectedBy() != null ? session.getLastCorrectedBy().getFullName() : null
        );
        dto.setCorrectionReason(session.getCorrectionReason());

        long present = records.stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count();
        long absent = records.size() - present;
        dto.setPresentCount(present);
        dto.setAbsentCount(absent);
        dto.setRecords(records.stream().map(this::toAttendanceRecordResponse).toList());
        return dto;
    }
}
