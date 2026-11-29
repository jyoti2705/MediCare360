
package com.medicare360.appointmentintegration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medicare360.appointment.repository.AppointmentRepository;
import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.doctor.entity.Doctor;
import com.medicare360.doctor.repository.DoctorRepository;
import com.medicare360.patient.entity.Patient;
import com.medicare360.patient.repository.PatientRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AppointmentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void patientShouldBookAppointmentAndViewIt() throws Exception {

        String password = "password123";

        // Create patient user
        String patientEmail =
                "patient-" + UUID.randomUUID() + "@gmail.com";

        AppUser patientUser = new AppUser();
        patientUser.setFullName("Integration Patient");
        patientUser.setEmail(patientEmail);
        patientUser.setPassword(passwordEncoder.encode(password));
        patientUser.setRole(UserRole.PATIENT);
        patientUser.setEnabled(true);

        patientUser = appUserRepository.save(patientUser);

        // Create patient profile
        Patient patient = new Patient();
        patient.setUser(patientUser);
        patient.setGender("Male");

        patient = patientRepository.save(patient);

        // Create doctor user
        String doctorEmail =
                "doctor-" + UUID.randomUUID() + "@gmail.com";

        AppUser doctorUser = new AppUser();
        doctorUser.setFullName("Integration Doctor");
        doctorUser.setEmail(doctorEmail);
        doctorUser.setPassword(passwordEncoder.encode(password));
        doctorUser.setRole(UserRole.DOCTOR);
        doctorUser.setEnabled(true);

        doctorUser = appUserRepository.save(doctorUser);

        // Create doctor profile
        Doctor doctor = new Doctor();
        doctor.setUser(doctorUser);
        doctor.setSpecialization("Cardiology");
        doctor.setAvailable(true);

        doctor = doctorRepository.save(doctor);

        // Login patient and obtain JWT
        String loginRequest = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(patientEmail, password);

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

        // Book appointment
        LocalDateTime appointmentDateTime =
                LocalDateTime.now().plusDays(2).withNano(0);

        String appointmentRequest = """
                {
                    "doctorId": %d,
                    "appointmentDateTime": "%s",
                    "reason": "Regular heart checkup"
                }
                """.formatted(doctor.getId(), appointmentDateTime);

        String appointmentResponse = mockMvc.perform(
                        post("/api/appointments")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(appointmentRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientId").value(patient.getId()))
                .andExpect(jsonPath("$.patientName")
                        .value("Integration Patient"))
                .andExpect(jsonPath("$.doctorId").value(doctor.getId()))
                .andExpect(jsonPath("$.doctorName")
                        .value("Integration Doctor"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.reason")
                        .value("Regular heart checkup"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode appointmentJson =
                objectMapper.readTree(appointmentResponse);

        assertNotNull(appointmentJson.get("appointmentId"));

        // Verify appointment is saved in database
        assertEquals(1, appointmentRepository
                .findByPatientUserEmail(patientEmail)
                .size());

        // Patient views their appointments
        mockMvc.perform(
                        get("/api/appointments/my")
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].patientName")
                        .value("Integration Patient"))
                .andExpect(jsonPath("$[0].doctorName")
                        .value("Integration Doctor"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }
}
