package com.campus.attendance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampusAttendanceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(
            java.util.Map.of("usernameOrEmail", username, "password", password)
        );
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("accessToken").asText();
    }

    @Test
    void fullWorkflow_gateSecurityAndFacultyAttendanceAndRoleProtection() throws Exception {
        String adminToken = loginAndGetToken("gateadmin", "Admin@123");
        String facultyToken = loginAndGetToken("faculty1", "Faculty@123");
        String studentToken = loginAndGetToken("student1", "Student@123");

        // 1. Role protection checks
        mockMvc.perform(get("/api/student/dashboard")
                .header("Authorization", "Bearer " + facultyToken))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/gate/entry")
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentCode\":\"STU2026003\"}"))
            .andExpect(status().isForbidden());

        // 2. Gate entry & duplicate entry rejection, then exit & duplicate exit rejection for STU2026003 (OUTSIDE)
        mockMvc.perform(post("/api/gate/entry")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentCode\":\"STU2026003\",\"remarks\":\"Test entry\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.currentCampusStatus", is("INSIDE")));

        mockMvc.perform(post("/api/gate/entry")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentCode\":\"STU2026003\"}"))
            .andExpect(status().isConflict());

        mockMvc.perform(post("/api/gate/exit")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentCode\":\"STU2026003\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.currentCampusStatus", is("OUTSIDE")));

        mockMvc.perform(post("/api/gate/exit")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentCode\":\"STU2026003\"}"))
            .andExpect(status().isConflict());

        // 3. Faculty tries to mark OUTSIDE student (student 4 = STU2026004) PRESENT -> 400 Bad Request
        String today = LocalDate.now().toString();
        String invalidPayload = """
            {
              "classId": 1,
              "subjectId": 1,
              "sessionDate": "%s",
              "sessionSlot": 1,
              "durationHours": 1.00,
              "topic": "Invalid test",
              "records": [
                { "studentId": 1, "status": "PRESENT" },
                { "studentId": 2, "status": "PRESENT" },
                { "studentId": 3, "status": "ABSENT" },
                { "studentId": 4, "status": "PRESENT" }
              ]
            }
            """.formatted(today);

        mockMvc.perform(post("/api/attendance/sessions")
                .header("Authorization", "Bearer " + facultyToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidPayload))
            .andExpect(status().isBadRequest());

        // 4. Faculty submits valid session -> 201 Created, duplicate slot -> 409 Conflict
        String validPayload = """
            {
              "classId": 1,
              "subjectId": 1,
              "sessionDate": "%s",
              "sessionSlot": 1,
              "durationHours": 1.00,
              "topic": "Heaps & Priority Queues",
              "records": [
                { "studentId": 1, "status": "PRESENT" },
                { "studentId": 2, "status": "PRESENT" },
                { "studentId": 3, "status": "ABSENT" },
                { "studentId": 4, "status": "ABSENT" }
              ]
            }
            """.formatted(today);

        mockMvc.perform(post("/api/attendance/sessions")
                .header("Authorization", "Bearer " + facultyToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(validPayload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.presentCount", is(2)))
            .andExpect(jsonPath("$.absentCount", is(2)));

        mockMvc.perform(post("/api/attendance/sessions")
                .header("Authorization", "Bearer " + facultyToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(validPayload))
            .andExpect(status().isConflict());

        // 5. Student 1 dashboard reflects 3 total hours, 3 present hours, 100.0%
        mockMvc.perform(get("/api/student/dashboard")
                .header("Authorization", "Bearer " + studentToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.studentCode", is("STU2026001")))
            .andExpect(jsonPath("$.attendancePercentage", is(100.0)));
    }
}
