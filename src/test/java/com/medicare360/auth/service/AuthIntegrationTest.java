
package com.medicare360.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registerAndLoginShouldWorkWithRealDatabase() throws Exception {

        String email = "integration-" + UUID.randomUUID() + "@gmail.com";
        String password = "password123";

        // Step 1: Register a new patient
        String registerRequest = """
                {
                    "fullName": "Integration Test User",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        String registerResponse = mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(registerRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message")
                        .value("Registration successful"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("PATIENT"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode registerJson = objectMapper.readTree(registerResponse);

        Long userId = registerJson.get("userId").asLong();

        // Step 2: Verify user was saved in H2 database
        AppUser savedUser = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new AssertionError("Registered user not found"));

        assertEquals(userId, savedUser.getId());
        assertEquals(email, savedUser.getEmail());
        assertNotEquals(password, savedUser.getPassword());

        // Step 3: Login with registered credentials
        String loginRequest = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Login successful"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("PATIENT"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void protectedEndpointShouldValidateJwtAndCheckRole() throws Exception {

        String email = "jwt-test-" + UUID.randomUUID() + "@gmail.com";
        String password = "password123";

        // Register patient
        String registerRequest = """
                {
                    "fullName": "JWT Integration User",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(registerRequest))
                .andExpect(status().isCreated());

        // Login and obtain JWT
        String loginRequest = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        String loginResponse = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = objectMapper.readTree(loginResponse)
                .get("token")
                .asText();

        // Without JWT, access should be unauthorized
        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isUnauthorized());

        // With valid PATIENT JWT, department viewing is allowed
        mockMvc.perform(
                        get("/api/departments")
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void departmentCreationShouldBeAllowedOnlyForAdmin() throws Exception {

        String password = "password123";

        // Step 1: Create PATIENT user
        String patientEmail = "patient-" + UUID.randomUUID() + "@gmail.com";

        AppUser patient = new AppUser();
        patient.setFullName("Integration Patient");
        patient.setEmail(patientEmail);
        patient.setPassword(passwordEncoder.encode(password));
        patient.setRole(UserRole.PATIENT);
        patient.setEnabled(true);

        appUserRepository.save(patient);

        // Step 2: Login as PATIENT
        String patientLogin = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(patientEmail, password);

        String patientResponse = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(patientLogin))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String patientToken = objectMapper.readTree(patientResponse)
                .get("token")
                .asText();

        // Step 3: PATIENT should not create department
        String departmentRequest = """
                {
                    "name": "Integration Cardiology",
                    "description": "Integration test department"
                }
                """;

        mockMvc.perform(
                        post("/api/departments")
                                .header("Authorization", "Bearer " + patientToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(departmentRequest))
                .andExpect(status().isForbidden());

        // Step 4: Create ADMIN user
        String adminEmail = "admin-" + UUID.randomUUID() + "@gmail.com";

        AppUser admin = new AppUser();
        admin.setFullName("Integration Admin");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(UserRole.ADMIN);
        admin.setEnabled(true);

        appUserRepository.save(admin);

        // Step 5: Login as ADMIN
        String adminLogin = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(adminEmail, password);

        String adminResponse = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(adminLogin))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String adminToken = objectMapper.readTree(adminResponse)
                .get("token")
                .asText();

        // Step 6: ADMIN should successfully create department
        mockMvc.perform(
                        post("/api/departments")
                                .header("Authorization", "Bearer " + adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(departmentRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name")
                        .value("Integration Cardiology"));
    }
}
