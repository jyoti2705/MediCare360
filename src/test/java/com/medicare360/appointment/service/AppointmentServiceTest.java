
package com.medicare360.appointment.service;

import com.medicare360.appointment.dto.AppointmentRequest;
import com.medicare360.appointment.dto.AppointmentResponse;
import com.medicare360.appointment.entity.Appointment;
import com.medicare360.appointment.enums.AppointmentStatus;
import com.medicare360.appointment.repository.AppointmentRepository;
import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.doctor.entity.Doctor;
import com.medicare360.doctor.repository.DoctorRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private AppUser createUser(Long id, String name, String email, UserRole role) {
        AppUser user = new AppUser();
        user.setId(id);
        user.setFullName(name);
        user.setEmail(email);
        user.setRole(role);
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
        lenient().when(doctor.getSpecialization()).thenReturn("Cardiology");
        lenient().when(doctor.getAvailable()).thenReturn(true);

        return doctor;
    }

    private AppointmentRequest createRequest(Long doctorId) {
        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(doctorId);
        request.setAppointmentDateTime(LocalDateTime.now().plusDays(2));
        request.setReason("Regular checkup");
        return request;
    }

    @Test
    void bookAppointmentSuccessfully() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);
        AppointmentRequest request = createRequest(20L);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));
        when(patientRepository.findByUserId(1L))
                .thenReturn(Optional.of(patient));
        when(doctorRepository.findById(20L))
                .thenReturn(Optional.of(doctor));
        when(appointmentRepository.existsByDoctorIdAndAppointmentDateTimeAndStatusNot(
                eq(20L), any(LocalDateTime.class), eq(AppointmentStatus.CANCELLED)))
                .thenReturn(false);

        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> {
                    Appointment appointment = invocation.getArgument(0);
                    appointment.setId(100L);
                    return appointment;
                });

        AppointmentResponse response =
                appointmentService.bookAppointment(request, "patient@gmail.com");

        assertNotNull(response);
        assertEquals(100L, response.getAppointmentId());
        assertEquals(10L, response.getPatientId());
        assertEquals(20L, response.getDoctorId());
        assertEquals(AppointmentStatus.PENDING, response.getStatus());
        assertEquals("Regular checkup", response.getReason());

        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void bookAppointmentShouldThrowWhenUserNotFound() {
        when(appUserRepository.findByEmail("missing@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.bookAppointment(
                        createRequest(20L), "missing@gmail.com"));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void bookAppointmentShouldRejectNonPatientRole() {
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.bookAppointment(
                        createRequest(20L), "doctor@gmail.com"));

        assertEquals("Only patients can book appointments", exception.getMessage());
        verifyNoInteractions(patientRepository, doctorRepository);
    }

    @Test
    void bookAppointmentShouldThrowWhenPatientProfileNotFound() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));
        when(patientRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.bookAppointment(
                        createRequest(20L), "patient@gmail.com"));

        assertEquals("Patient profile not found", exception.getMessage());
    }

    @Test
    void bookAppointmentShouldThrowWhenDoctorNotFound() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        Patient patient = createPatient(10L, patientUser);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));
        when(patientRepository.findByUserId(1L))
                .thenReturn(Optional.of(patient));
        when(doctorRepository.findById(20L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.bookAppointment(
                        createRequest(20L), "patient@gmail.com"));

        assertEquals("Doctor not found", exception.getMessage());
    }

    @Test
    void bookAppointmentShouldRejectUnavailableDoctor() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);
        when(doctor.getAvailable()).thenReturn(false);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));
        when(patientRepository.findByUserId(1L))
                .thenReturn(Optional.of(patient));
        when(doctorRepository.findById(20L))
                .thenReturn(Optional.of(doctor));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.bookAppointment(
                        createRequest(20L), "patient@gmail.com"));

        assertEquals("Doctor is currently unavailable", exception.getMessage());
    }

    @Test
    void bookAppointmentShouldRejectAlreadyBookedSlot() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));
        when(patientRepository.findByUserId(1L))
                .thenReturn(Optional.of(patient));
        when(doctorRepository.findById(20L))
                .thenReturn(Optional.of(doctor));
        when(appointmentRepository.existsByDoctorIdAndAppointmentDateTimeAndStatusNot(
                eq(20L), any(LocalDateTime.class), eq(AppointmentStatus.CANCELLED)))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.bookAppointment(
                        createRequest(20L), "patient@gmail.com"));

        assertEquals("This appointment slot is already booked", exception.getMessage());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void getMyAppointmentsShouldReturnAppointments() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(2));
        appointment.setReason("Regular checkup");
        appointment.setStatus(AppointmentStatus.PENDING);

        when(appointmentRepository.findByPatientUserEmail("patient@gmail.com"))
                .thenReturn(List.of(appointment));

        List<AppointmentResponse> responses =
                appointmentService.getMyAppointments("patient@gmail.com");

        assertEquals(1, responses.size());
        assertEquals(100L, responses.get(0).getAppointmentId());
        assertEquals("Test Patient", responses.get(0).getPatientName());
        assertEquals("Test Doctor", responses.get(0).getDoctorName());
    }

    @Test
    void getDoctorAppointmentsShouldReturnAppointments() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(2));
        appointment.setReason("Regular checkup");
        appointment.setStatus(AppointmentStatus.PENDING);

        when(appointmentRepository.findByDoctorUserEmail("doctor@gmail.com"))
                .thenReturn(List.of(appointment));

        List<AppointmentResponse> responses =
                appointmentService.getDoctorAppointments("doctor@gmail.com");

        assertEquals(1, responses.size());
        assertEquals(100L, responses.get(0).getAppointmentId());
        assertEquals("Test Doctor", responses.get(0).getDoctorName());
        assertEquals("Cardiology", responses.get(0).getSpecialization());
    }

    @Test
    void cancelAppointmentSuccessfully() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(2));
        appointment.setReason("Regular checkup");
        appointment.setStatus(AppointmentStatus.PENDING);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppointmentResponse response =
                appointmentService.cancelAppointment(100L, "patient@gmail.com");

        assertEquals(AppointmentStatus.CANCELLED, response.getStatus());
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void cancelAppointmentShouldRejectNonPatientRole() {
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(
                        100L, "doctor@gmail.com"));

        assertEquals("Only patients can cancel appointments", exception.getMessage());
        verifyNoInteractions(appointmentRepository);
    }

    @Test
    void cancelAppointmentShouldThrowWhenAppointmentNotFound() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(
                        100L, "patient@gmail.com"));

        assertEquals("Appointment not found", exception.getMessage());
    }

    @Test
    void cancelAppointmentShouldRejectAnotherPatientsAppointment() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser anotherPatientUser = createUser(
                3L, "Another Patient", "another@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient anotherPatient = createPatient(11L, anotherPatientUser);
        Doctor doctor = createDoctor(20L, doctorUser);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(anotherPatient);
        appointment.setDoctor(doctor);
        appointment.setStatus(AppointmentStatus.PENDING);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.of(appointment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(
                        100L, "patient@gmail.com"));

        assertEquals("You are not authorized to cancel this appointment",
                exception.getMessage());
    }

    @Test
    void cancelAppointmentShouldRejectAlreadyCancelledAppointment() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStatus(AppointmentStatus.CANCELLED);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.of(appointment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(
                        100L, "patient@gmail.com"));

        assertEquals("Only pending or confirmed appointments can be cancelled",
                exception.getMessage());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void cancelAppointmentShouldThrowWhenUserNotFound() {
        when(appUserRepository.findByEmail("missing@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(
                        100L, "missing@gmail.com"));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void updateAppointmentStatusSuccessfully() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStatus(AppointmentStatus.PENDING);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppointmentResponse response =
                appointmentService.updateAppointmentStatus(
                        100L, AppointmentStatus.CONFIRMED, "doctor@gmail.com");

        assertEquals(AppointmentStatus.CONFIRMED, response.getStatus());
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void updateAppointmentStatusShouldRejectNonDoctorRole() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.updateAppointmentStatus(
                        100L, AppointmentStatus.CONFIRMED, "patient@gmail.com"));

        assertEquals("Only doctors can update appointment status",
                exception.getMessage());
        verifyNoInteractions(appointmentRepository);
    }

    @Test
    void updateAppointmentStatusShouldThrowWhenAppointmentNotFound() {
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.updateAppointmentStatus(
                        100L, AppointmentStatus.CONFIRMED, "doctor@gmail.com"));

        assertEquals("Appointment not found", exception.getMessage());
    }

    @Test
    void updateAppointmentStatusShouldRejectAnotherDoctorsAppointment() {
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);
        AppUser anotherDoctorUser = createUser(
                3L, "Another Doctor", "another@gmail.com", UserRole.DOCTOR);
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);

        Patient patient = createPatient(10L, patientUser);
        Doctor anotherDoctor = createDoctor(30L, anotherDoctorUser);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(patient);
        appointment.setDoctor(anotherDoctor);
        appointment.setStatus(AppointmentStatus.PENDING);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.of(appointment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.updateAppointmentStatus(
                        100L, AppointmentStatus.CONFIRMED, "doctor@gmail.com"));

        assertEquals("You are not authorized to update this appointment",
                exception.getMessage());
    }

    @Test
    void updateAppointmentStatusShouldRejectNonPendingAppointment() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStatus(AppointmentStatus.CONFIRMED);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.of(appointment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.updateAppointmentStatus(
                        100L, AppointmentStatus.REJECTED, "doctor@gmail.com"));

        assertEquals("Only pending appointments can be updated",
                exception.getMessage());
    }

    @Test
    void updateAppointmentStatusShouldRejectInvalidNewStatus() {
        AppUser patientUser = createUser(
                1L, "Test Patient", "patient@gmail.com", UserRole.PATIENT);
        AppUser doctorUser = createUser(
                2L, "Test Doctor", "doctor@gmail.com", UserRole.DOCTOR);

        Patient patient = createPatient(10L, patientUser);
        Doctor doctor = createDoctor(20L, doctorUser);

        Appointment appointment = new Appointment();
        appointment.setId(100L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStatus(AppointmentStatus.PENDING);

        when(appUserRepository.findByEmail("doctor@gmail.com"))
                .thenReturn(Optional.of(doctorUser));
        when(appointmentRepository.findById(100L))
                .thenReturn(Optional.of(appointment));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.updateAppointmentStatus(
                        100L, AppointmentStatus.CANCELLED, "doctor@gmail.com"));

        assertEquals("Invalid appointment status", exception.getMessage());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void updateAppointmentStatusShouldThrowWhenUserNotFound() {
        when(appUserRepository.findByEmail("missing@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.updateAppointmentStatus(
                        100L, AppointmentStatus.CONFIRMED, "missing@gmail.com"));

        assertEquals("User not found", exception.getMessage());
    }
}
