
package com.medicare360.laboratory.service;

import com.medicare360.appointment.enums.AppointmentStatus;
import com.medicare360.appointment.repository.AppointmentRepository;
import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.doctor.entity.Doctor;
import com.medicare360.doctor.repository.DoctorRepository;
import com.medicare360.laboratory.dto.LabTestRequest;
import com.medicare360.laboratory.dto.LabTestUpdateRequest;
import com.medicare360.laboratory.entity.LabTest;
import com.medicare360.laboratory.repository.LabTestRepository;
import com.medicare360.patient.entity.Patient;
import com.medicare360.patient.repository.PatientRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LabTestServiceTest {

    @Mock
    private LabTestRepository labTestRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private LabTestService labTestService;

    @Test
    void createTestSuccessfully() {

        AppUser user = createUser(1L, "doctor@gmail.com", UserRole.DOCTOR);
        Doctor doctor = createDoctor(10L, user);
        Patient patient = createPatient(
                20L,
                createUser(2L, "patient@gmail.com", UserRole.PATIENT)
        );

        LabTestRequest request = createRequest();

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(patientRepository.findById(20L))
                .thenReturn(Optional.of(patient));

        when(appointmentRepository.existsByDoctorIdAndPatientIdAndStatusIn(
                eq(10L),
                eq(20L),
                eq(List.of(
                        AppointmentStatus.CONFIRMED,
                        AppointmentStatus.COMPLETED
                ))
        )).thenReturn(true);

        when(labTestRepository.save(any(LabTest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = labTestService.createTest(request, "doctor@gmail.com");

        assertEquals(20L, response.getPatientId());
        assertEquals(10L, response.getDoctorId());
        assertEquals("Blood Test", response.getTestName());
        assertEquals("Routine blood examination", response.getDescription());

        verify(labTestRepository).save(any(LabTest.class));
    }

    @Test
    void createTestShouldRejectWhenNoValidAppointmentExists() {

        AppUser user = createUser(1L, "doctor@gmail.com", UserRole.DOCTOR);
        Doctor doctor = createDoctor(10L, user);
        Patient patient = createPatient(
                20L,
                createUser(2L, "patient@gmail.com", UserRole.PATIENT)
        );

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(patientRepository.findById(20L))
                .thenReturn(Optional.of(patient));

        when(appointmentRepository.existsByDoctorIdAndPatientIdAndStatusIn(
                eq(10L),
                eq(20L),
                anyList()
        )).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.createTest(
                        createRequest(), "doctor@gmail.com"
                )
        );

        assertEquals(
                "You can order lab tests only for patients "
                        + "with a confirmed or completed appointment",
                exception.getMessage()
        );

        verify(labTestRepository, never()).save(any(LabTest.class));
    }

    @Test
    void createTestShouldThrowWhenUserNotFound() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.createTest(
                        createRequest(), "unknown@gmail.com"
                )
        );
    }

    @Test
    void createTestShouldRejectNonDoctorRole() {

        AppUser user = createUser(2L, "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.createTest(
                        createRequest(), "patient@gmail.com"
                )
        );

        assertEquals("Only doctors can order lab tests", exception.getMessage());
    }

    @Test
    void createTestShouldThrowWhenDoctorProfileNotFound() {

        AppUser user = createUser(1L, "doctor@gmail.com", UserRole.DOCTOR);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.createTest(
                        createRequest(), "doctor@gmail.com"
                )
        );
    }

    @Test
    void createTestShouldThrowWhenPatientNotFound() {

        AppUser user = createUser(1L, "doctor@gmail.com", UserRole.DOCTOR);
        Doctor doctor = createDoctor(10L, user);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(patientRepository.findById(20L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.createTest(
                        createRequest(), "doctor@gmail.com"
                )
        );
    }

    @Test
    void getMyTestsShouldReturnLabTests() {

        Patient patient = createPatient(
                20L, createUser(2L, "patient@gmail.com", UserRole.PATIENT)
        );

        Doctor doctor = createDoctor(
                10L, createUser(1L, "doctor@gmail.com", UserRole.DOCTOR)
        );

        LabTest test = createLabTest(patient, doctor);

        when(labTestRepository.findByPatientUserEmail("patient@gmail.com"))
                .thenReturn(List.of(test));

        var response = labTestService.getMyTests("patient@gmail.com");

        assertEquals(1, response.size());
        assertEquals("Blood Test", response.get(0).getTestName());
        assertEquals(20L, response.get(0).getPatientId());
    }

    @Test
    void getMyTestsShouldReturnEmptyList() {

        when(labTestRepository.findByPatientUserEmail("patient@gmail.com"))
                .thenReturn(List.of());

        var response = labTestService.getMyTests("patient@gmail.com");

        assertTrue(response.isEmpty());
    }

    @Test
    void getDoctorTestsShouldReturnLabTests() {

        Patient patient = createPatient(
                20L, createUser(2L, "patient@gmail.com", UserRole.PATIENT)
        );

        Doctor doctor = createDoctor(
                10L, createUser(1L, "doctor@gmail.com", UserRole.DOCTOR)
        );

        LabTest test = createLabTest(patient, doctor);

        when(labTestRepository.findByDoctorUserEmail("doctor@gmail.com"))
                .thenReturn(List.of(test));

        var response = labTestService.getDoctorTests("doctor@gmail.com");

        assertEquals(1, response.size());
        assertEquals("Blood Test", response.get(0).getTestName());
        assertEquals(10L, response.get(0).getDoctorId());
    }

    @Test
    void getDoctorTestsShouldReturnEmptyList() {

        when(labTestRepository.findByDoctorUserEmail("doctor@gmail.com"))
                .thenReturn(List.of());

        var response = labTestService.getDoctorTests("doctor@gmail.com");

        assertTrue(response.isEmpty());
    }

    @Test
    void updateTestResultSuccessfully() {

        AppUser user = createUser(1L, "doctor@gmail.com", UserRole.DOCTOR);
        Doctor doctor = createDoctor(10L, user);

        Patient patient = createPatient(
                20L, createUser(2L, "patient@gmail.com", UserRole.PATIENT)
        );

        LabTest test = createLabTest(patient, doctor);

        LabTestUpdateRequest request =
                createUpdateRequest("Normal", "COMPLETED");

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(labTestRepository.findById(100L))
                .thenReturn(Optional.of(test));

        when(labTestRepository.save(test)).thenReturn(test);

        var response = labTestService.updateTestResult(
                100L, request, "doctor@gmail.com"
        );

        assertEquals("Normal", response.getResult());
        assertEquals("COMPLETED", response.getStatus());

        verify(labTestRepository).save(test);
    }

    @Test
    void updateTestResultShouldThrowWhenUserNotFound() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.updateTestResult(
                        100L,
                        createUpdateRequest("Normal", "COMPLETED"),
                        "unknown@gmail.com"
                )
        );
    }

    @Test
    void updateTestResultShouldRejectNonDoctorRole() {

        AppUser user = createUser(2L, "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.updateTestResult(
                        100L,
                        createUpdateRequest("Normal", "COMPLETED"),
                        "patient@gmail.com"
                )
        );

        assertEquals("Only doctors can update lab results", exception.getMessage());
    }

    @Test
    void updateTestResultShouldThrowWhenDoctorProfileNotFound() {

        AppUser user = createUser(1L, "doctor@gmail.com", UserRole.DOCTOR);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.updateTestResult(
                        100L,
                        createUpdateRequest("Normal", "COMPLETED"),
                        "doctor@gmail.com"
                )
        );
    }

    @Test
    void updateTestResultShouldThrowWhenLabTestNotFound() {

        AppUser user = createUser(1L, "doctor@gmail.com", UserRole.DOCTOR);
        Doctor doctor = createDoctor(10L, user);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(labTestRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.updateTestResult(
                        100L,
                        createUpdateRequest("Normal", "COMPLETED"),
                        "doctor@gmail.com"
                )
        );
    }

    @Test
    void updateTestResultShouldRejectAnotherDoctorsLabTest() {

        AppUser user = createUser(1L, "doctor@gmail.com", UserRole.DOCTOR);
        Doctor doctor = createDoctor(10L, user);

        Doctor anotherDoctor = createDoctor(
                11L, createUser(3L, "another@gmail.com", UserRole.DOCTOR)
        );

        Patient patient = createPatient(
                20L, createUser(2L, "patient@gmail.com", UserRole.PATIENT)
        );

        LabTest test = createLabTest(patient, anotherDoctor);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(labTestRepository.findById(100L))
                .thenReturn(Optional.of(test));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.updateTestResult(
                        100L,
                        createUpdateRequest("Normal", "COMPLETED"),
                        "doctor@gmail.com"
                )
        );

        assertEquals(
                "You cannot update another doctor's lab test",
                exception.getMessage()
        );

        verify(labTestRepository, never()).save(any(LabTest.class));
    }

    @Test
    void updateTestResultShouldRejectInvalidStatus() {

        AppUser user = createUser(1L, "doctor@gmail.com", UserRole.DOCTOR);
        Doctor doctor = createDoctor(10L, user);

        Patient patient = createPatient(
                20L, createUser(2L, "patient@gmail.com", UserRole.PATIENT)
        );

        LabTest test = createLabTest(patient, doctor);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(labTestRepository.findById(100L))
                .thenReturn(Optional.of(test));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> labTestService.updateTestResult(
                        100L,
                        createUpdateRequest("Normal", "INVALID"),
                        "doctor@gmail.com"
                )
        );

        assertEquals("Invalid lab test status", exception.getMessage());
    }

    private LabTestRequest createRequest() {

        LabTestRequest request = new LabTestRequest();
        request.setPatientId(20L);
        request.setTestName("Blood Test");
        request.setDescription("Routine blood examination");

        return request;
    }

    private LabTestUpdateRequest createUpdateRequest(String result, String status) {

        LabTestUpdateRequest request = new LabTestUpdateRequest();
        request.setResult(result);
        request.setStatus(status);

        return request;
    }

    private AppUser createUser(Long id, String email, UserRole role) {

        AppUser user = new AppUser();
        user.setId(id);
        user.setEmail(email);
        user.setRole(role);
        user.setFullName(
                role == UserRole.DOCTOR ? "Doctor One" : "Patient One"
        );

        return user;
    }

    private Patient createPatient(Long id, AppUser user) {

        Patient patient = mock(Patient.class);

        lenient().when(patient.getId()).thenReturn(id);
        lenient().when(patient.getUser()).thenReturn(user);

        return patient;
    }

    private Doctor createDoctor(Long id, AppUser user) {

        Doctor doctor = mock(Doctor.class);

        lenient().when(doctor.getId()).thenReturn(id);
        lenient().when(doctor.getUser()).thenReturn(user);

        return doctor;
    }

    private LabTest createLabTest(Patient patient, Doctor doctor) {

        LabTest test = new LabTest();
        test.setPatient(patient);
        test.setDoctor(doctor);
        test.setTestName("Blood Test");
        test.setDescription("Routine blood examination");
        test.setResult("Pending");
        test.setStatus("ORDERED");
        test.setTestDate(LocalDate.now());

        return test;
    }
}
