
package com.medicare360.medicalrecord.service;

import com.medicare360.appointment.enums.AppointmentStatus;
import com.medicare360.appointment.repository.AppointmentRepository;
import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.doctor.entity.Doctor;
import com.medicare360.doctor.repository.DoctorRepository;
import com.medicare360.medicalrecord.dto.MedicalRecordRequest;
import com.medicare360.medicalrecord.dto.MedicalRecordResponse;
import com.medicare360.medicalrecord.entity.MedicalRecord;
import com.medicare360.medicalrecord.repository.MedicalRecordRepository;
import com.medicare360.patient.entity.Patient;
import com.medicare360.patient.repository.PatientRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicalRecordServiceTest {

    @Mock
    private MedicalRecordRepository medicalRecordRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private MedicalRecordService medicalRecordService;

    @Test
    void createRecordSuccessfully() {

        AppUser doctorUser = createUser(
                1L, "doctor@gmail.com", UserRole.DOCTOR);

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        Doctor doctor = createDoctor(10L, doctorUser);
        Patient patient = createPatient(20L, patientUser);

        MedicalRecordRequest request = createRequest();

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));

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

        when(medicalRecordRepository.save(any(MedicalRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MedicalRecordResponse response =
                medicalRecordService.createRecord(request, "doctor@gmail.com");

        assertEquals(20L, response.getPatientId());
        assertEquals("Patient One", response.getPatientName());
        assertEquals(10L, response.getDoctorId());
        assertEquals("Doctor One", response.getDoctorName());
        assertEquals("Fever", response.getDiagnosis());
        assertEquals("Headache", response.getSymptoms());
        assertEquals("Medication", response.getTreatment());
        assertEquals("Follow-up required", response.getNotes());

        verify(medicalRecordRepository).save(any(MedicalRecord.class));
    }

    @Test
    void createRecordShouldThrowWhenUserNotFound() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        MedicalRecordRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordService.createRecord(
                        request, "unknown@gmail.com"));

        assertEquals("User not found", exception.getMessage());

        verify(medicalRecordRepository, never())
                .save(any(MedicalRecord.class));
    }

    @Test
    void createRecordShouldRejectNonDoctorRole() {

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));

        MedicalRecordRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordService.createRecord(
                        request, "patient@gmail.com"));

        assertEquals(
                "Only doctors can create medical records",
                exception.getMessage());

        verify(doctorRepository, never()).findByUserId(any());
        verify(medicalRecordRepository, never())
                .save(any(MedicalRecord.class));
    }

    @Test
    void createRecordShouldThrowWhenDoctorProfileNotFound() {

        AppUser doctorUser = createUser(
                1L, "doctor@gmail.com", UserRole.DOCTOR);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        MedicalRecordRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordService.createRecord(
                        request, "doctor@gmail.com"));

        assertEquals("Doctor profile not found", exception.getMessage());

        verify(medicalRecordRepository, never())
                .save(any(MedicalRecord.class));
    }

    @Test
    void createRecordShouldThrowWhenPatientNotFound() {

        AppUser doctorUser = createUser(
                1L, "doctor@gmail.com", UserRole.DOCTOR);

        Doctor doctor = createDoctor(10L, doctorUser);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(patientRepository.findById(20L))
                .thenReturn(Optional.empty());

        MedicalRecordRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordService.createRecord(
                        request, "doctor@gmail.com"));

        assertEquals("Patient not found", exception.getMessage());

        verify(medicalRecordRepository, never())
                .save(any(MedicalRecord.class));
    }

    @Test
    void createRecordShouldRejectPatientWithoutValidAppointment() {

        AppUser doctorUser = createUser(
                1L, "doctor@gmail.com", UserRole.DOCTOR);

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        Doctor doctor = createDoctor(10L, doctorUser);
        Patient patient = createPatient(20L, patientUser);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));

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
        )).thenReturn(false);

        MedicalRecordRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordService.createRecord(
                        request, "doctor@gmail.com"));

        assertEquals(
                "You can create a medical record only for patients "
                        + "with a confirmed or completed appointment",
                exception.getMessage());

        verify(medicalRecordRepository, never())
                .save(any(MedicalRecord.class));
    }

    @Test
    void getMyRecordsShouldReturnMedicalRecords() {

        MedicalRecord record = createMedicalRecord();

        when(medicalRecordRepository.findByPatientUserEmail(
                "patient@gmail.com"))
                .thenReturn(List.of(record));

        List<MedicalRecordResponse> responses =
                medicalRecordService.getMyRecords("patient@gmail.com");

        assertEquals(1, responses.size());
        assertEquals("Fever", responses.get(0).getDiagnosis());
        assertEquals(20L, responses.get(0).getPatientId());

        verify(medicalRecordRepository)
                .findByPatientUserEmail("patient@gmail.com");
    }

    @Test
    void getMyRecordsShouldReturnEmptyList() {

        when(medicalRecordRepository.findByPatientUserEmail(
                "patient@gmail.com"))
                .thenReturn(List.of());

        List<MedicalRecordResponse> responses =
                medicalRecordService.getMyRecords("patient@gmail.com");

        assertTrue(responses.isEmpty());
    }

    @Test
    void getDoctorRecordsShouldReturnMedicalRecords() {

        MedicalRecord record = createMedicalRecord();

        when(medicalRecordRepository.findByDoctorUserEmail(
                "doctor@gmail.com"))
                .thenReturn(List.of(record));

        List<MedicalRecordResponse> responses =
                medicalRecordService.getDoctorRecords("doctor@gmail.com");

        assertEquals(1, responses.size());
        assertEquals("Fever", responses.get(0).getDiagnosis());
        assertEquals(10L, responses.get(0).getDoctorId());

        verify(medicalRecordRepository)
                .findByDoctorUserEmail("doctor@gmail.com");
    }

    @Test
    void getDoctorRecordsShouldReturnEmptyList() {

        when(medicalRecordRepository.findByDoctorUserEmail(
                "doctor@gmail.com"))
                .thenReturn(List.of());

        List<MedicalRecordResponse> responses =
                medicalRecordService.getDoctorRecords("doctor@gmail.com");

        assertTrue(responses.isEmpty());
    }

    private MedicalRecordRequest createRequest() {

        MedicalRecordRequest request = new MedicalRecordRequest();

        request.setPatientId(20L);
        request.setDiagnosis("Fever");
        request.setSymptoms("Headache");
        request.setTreatment("Medication");
        request.setNotes("Follow-up required");

        return request;
    }

    private AppUser createUser(Long id, String email, UserRole role) {

        AppUser user = new AppUser();

        user.setId(id);
        user.setEmail(email);
        user.setRole(role);
        user.setFullName(
                role == UserRole.DOCTOR ? "Doctor One" : "Patient One");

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

    private MedicalRecord createMedicalRecord() {

        AppUser doctorUser = createUser(
                1L, "doctor@gmail.com", UserRole.DOCTOR);

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        Patient patient = createPatient(20L, patientUser);
        Doctor doctor = createDoctor(10L, doctorUser);

        MedicalRecord record = mock(MedicalRecord.class);

        lenient().when(record.getPatient()).thenReturn(patient);
        lenient().when(record.getDoctor()).thenReturn(doctor);
        lenient().when(record.getDiagnosis()).thenReturn("Fever");
        lenient().when(record.getSymptoms()).thenReturn("Headache");
        lenient().when(record.getTreatment()).thenReturn("Medication");
        lenient().when(record.getNotes()).thenReturn("Follow-up required");
        lenient().when(record.getRecordDate())
                .thenReturn(LocalDateTime.now());
        lenient().when(record.getCreatedAt())
                .thenReturn(LocalDateTime.now());

        return record;
    }
}
