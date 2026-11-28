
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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppUserRepository appUserRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AppUserRepository appUserRepository) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public AppointmentResponse bookAppointment(
            AppointmentRequest request,
            String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.PATIENT) {
            throw new IllegalArgumentException(
                    "Only patients can book appointments");
        }

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Patient profile not found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Doctor not found"));

        if (!Boolean.TRUE.equals(doctor.getAvailable())) {
            throw new IllegalArgumentException(
                    "Doctor is currently unavailable");
        }

        LocalDateTime appointmentDateTime =
                request.getAppointmentDateTime();

        boolean slotBooked = appointmentRepository
                .existsByDoctorIdAndAppointmentDateTimeAndStatusNot(
                        doctor.getId(),
                        appointmentDateTime,
                        AppointmentStatus.CANCELLED
                );

        if (slotBooked) {
            throw new IllegalArgumentException(
                    "This appointment slot is already booked");
        }

        Appointment appointment = new Appointment();

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(appointmentDateTime);
        appointment.setReason(request.getReason());
        appointment.setStatus(AppointmentStatus.PENDING);

        Appointment savedAppointment =
                appointmentRepository.save(appointment);

        return mapToResponse(savedAppointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments(String email) {

        return appointmentRepository.findByPatientUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(String email) {

        return appointmentRepository.findByDoctorUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Patient cancels their own appointment
    @Transactional
    public AppointmentResponse cancelAppointment(
            Long appointmentId,
            String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.PATIENT) {
            throw new IllegalArgumentException(
                    "Only patients can cancel appointments");
        }

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Appointment not found"));

        // Verify appointment ownership
        if (!appointment.getPatient().getUser().getId()
                .equals(user.getId())) {

            throw new IllegalArgumentException(
                    "You are not authorized to cancel this appointment");
        }

        // Only PENDING or CONFIRMED appointments can be cancelled
        if (appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {

            throw new IllegalArgumentException(
                    "Only pending or confirmed appointments can be cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);

        Appointment updatedAppointment =
                appointmentRepository.save(appointment);

        return mapToResponse(updatedAppointment);
    }

    @Transactional
    public AppointmentResponse updateAppointmentStatus(
            Long appointmentId,
            AppointmentStatus newStatus,
            String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException(
                    "Only doctors can update appointment status");
        }

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Appointment not found"));

        if (!appointment.getDoctor().getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to update this appointment");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending appointments can be updated");
        }

        if (newStatus != AppointmentStatus.CONFIRMED
                && newStatus != AppointmentStatus.REJECTED) {
            throw new IllegalArgumentException(
                    "Invalid appointment status");
        }

        appointment.setStatus(newStatus);

        Appointment updatedAppointment =
                appointmentRepository.save(appointment);

        return mapToResponse(updatedAppointment);
    }

    private AppointmentResponse mapToResponse(
            Appointment appointment) {

        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getUser().getFullName(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getUser().getFullName(),
                appointment.getDoctor().getSpecialization(),
                appointment.getAppointmentDateTime(),
                appointment.getReason(),
                appointment.getStatus(),
                appointment.getCreatedAt()
        );
    }
}
