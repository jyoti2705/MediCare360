
package com.medicare360.prescription.service;

import com.medicare360.appointment.enums.AppointmentStatus;
import com.medicare360.appointment.repository.AppointmentRepository;
import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.doctor.entity.Doctor;
import com.medicare360.doctor.repository.DoctorRepository;
import com.medicare360.patient.entity.Patient;
import com.medicare360.patient.repository.PatientRepository;
import com.medicare360.prescription.dto.PrescriptionRequest;
import com.medicare360.prescription.dto.PrescriptionResponse;
import com.medicare360.prescription.entity.Prescription;
import com.medicare360.prescription.repository.PrescriptionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrescriptionServiceTest {

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private PrescriptionService prescriptionService;

    @Test
    void createPrescriptionSuccessfully() {

        AppUser doctorUser = createUser(
                1L, "doctor@gmail.com", UserRole.DOCTOR);

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        Doctor doctor = createDoctor(10L, doctorUser);
        Patient patient = createPatient(20L, patientUser);

        PrescriptionRequest request = createRequest();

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

        when(prescriptionRepository.save(any(Prescription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PrescriptionResponse response =
                prescriptionService.createPrescription(
                        request, "doctor@gmail.com");

        assertEquals(20L, response.getPatientId());
        assertEquals("Patient One", response.getPatientName());
        assertEquals(10L, response.getDoctorId());
        assertEquals("Doctor One", response.getDoctorName());
        assertEquals("Paracetamol", response.getMedicineName());
        assertEquals("500mg", response.getDosage());
        assertEquals("Twice a day", response.getFrequency());
        assertEquals(5, response.getDurationDays());
        assertEquals("Take after food", response.getInstructions());

        verify(prescriptionRepository).save(any(Prescription.class));
    }

    @Test
    void createPrescriptionShouldThrowWhenUserNotFound() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        PrescriptionRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> prescriptionService.createPrescription(
                        request, "unknown@gmail.com"));

        assertEquals("User not found", exception.getMessage());

        verify(prescriptionRepository, never())
                .save(any(Prescription.class));
    }

    @Test
    void createPrescriptionShouldRejectNonDoctorRole() {

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));

        PrescriptionRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> prescriptionService.createPrescription(
                        request, "patient@gmail.com"));

        assertEquals(
                "Only doctors can create prescriptions",
                exception.getMessage());

        verify(doctorRepository, never()).findByUserId(any());
        verify(prescriptionRepository, never())
                .save(any(Prescription.class));
    }

    @Test
    void createPrescriptionShouldThrowWhenDoctorProfileNotFound() {

        AppUser doctorUser = createUser(
                1L, "doctor@gmail.com", UserRole.DOCTOR);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        PrescriptionRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> prescriptionService.createPrescription(
                        request, "doctor@gmail.com"));

        assertEquals("Doctor profile not found", exception.getMessage());

        verify(prescriptionRepository, never())
                .save(any(Prescription.class));
    }

    @Test
    void createPrescriptionShouldThrowWhenPatientNotFound() {

        AppUser doctorUser = createUser(
                1L, "doctor@gmail.com", UserRole.DOCTOR);

        Doctor doctor = createDoctor(10L, doctorUser);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(patientRepository.findById(20L))
                .thenReturn(Optional.empty());

        PrescriptionRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> prescriptionService.createPrescription(
                        request, "doctor@gmail.com"));

        assertEquals("Patient not found", exception.getMessage());

        verify(prescriptionRepository, never())
                .save(any(Prescription.class));
    }

    @Test
    void createPrescriptionShouldRejectPatientWithoutValidAppointment() {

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

        PrescriptionRequest request = createRequest();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> prescriptionService.createPrescription(
                        request, "doctor@gmail.com"));

        assertEquals(
                "You can create a prescription only for patients "
                        + "with a confirmed or completed appointment",
                exception.getMessage());

        verify(prescriptionRepository, never())
                .save(any(Prescription.class));
    }

    @Test
    void getMyPrescriptionsShouldReturnPrescriptions() {

        Prescription prescription = createPrescription();

        when(prescriptionRepository.findByPatientUserEmail(
                "patient@gmail.com"))
                .thenReturn(List.of(prescription));

        List<PrescriptionResponse> responses =
                prescriptionService.getMyPrescriptions("patient@gmail.com");

        assertEquals(1, responses.size());
        assertEquals("Paracetamol", responses.get(0).getMedicineName());
        assertEquals(20L, responses.get(0).getPatientId());

        verify(prescriptionRepository)
                .findByPatientUserEmail("patient@gmail.com");
    }

    @Test
    void getMyPrescriptionsShouldReturnEmptyList() {

        when(prescriptionRepository.findByPatientUserEmail(
                "patient@gmail.com"))
                .thenReturn(List.of());

        List<PrescriptionResponse> responses =
                prescriptionService.getMyPrescriptions("patient@gmail.com");

        assertTrue(responses.isEmpty());
    }

    @Test
    void getDoctorPrescriptionsShouldReturnPrescriptions() {

        Prescription prescription = createPrescription();

        when(prescriptionRepository.findByDoctorUserEmail(
                "doctor@gmail.com"))
                .thenReturn(List.of(prescription));

        List<PrescriptionResponse> responses =
                prescriptionService.getDoctorPrescriptions("doctor@gmail.com");

        assertEquals(1, responses.size());
        assertEquals("Paracetamol", responses.get(0).getMedicineName());
        assertEquals(10L, responses.get(0).getDoctorId());

        verify(prescriptionRepository)
                .findByDoctorUserEmail("doctor@gmail.com");
    }

    @Test
    void getDoctorPrescriptionsShouldReturnEmptyList() {

        when(prescriptionRepository.findByDoctorUserEmail(
                "doctor@gmail.com"))
                .thenReturn(List.of());

        List<PrescriptionResponse> responses =
                prescriptionService.getDoctorPrescriptions("doctor@gmail.com");

        assertTrue(responses.isEmpty());
    }

    private PrescriptionRequest createRequest() {

        PrescriptionRequest request = new PrescriptionRequest();

        request.setPatientId(20L);
        request.setMedicineName("Paracetamol");
        request.setDosage("500mg");
        request.setFrequency("Twice a day");
        request.setDurationDays(5);
        request.setInstructions("Take after food");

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

    private Prescription createPrescription() {

        AppUser doctorUser = createUser(
                1L, "doctor@gmail.com", UserRole.DOCTOR);

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        Patient patient = createPatient(20L, patientUser);
        Doctor doctor = createDoctor(10L, doctorUser);

        Prescription prescription = mock(Prescription.class);

        lenient().when(prescription.getPatient()).thenReturn(patient);
        lenient().when(prescription.getDoctor()).thenReturn(doctor);
        lenient().when(prescription.getMedicineName())
                .thenReturn("Paracetamol");
        lenient().when(prescription.getDosage()).thenReturn("500mg");
        lenient().when(prescription.getFrequency())
                .thenReturn("Twice a day");
        lenient().when(prescription.getDurationDays()).thenReturn(5);
        lenient().when(prescription.getInstructions())
                .thenReturn("Take after food");
        lenient().when(prescription.getPrescribedDate())
                .thenReturn(LocalDate.now());
        lenient().when(prescription.getCreatedAt())
                .thenReturn(LocalDateTime.now());

        return prescription;
    }
}
