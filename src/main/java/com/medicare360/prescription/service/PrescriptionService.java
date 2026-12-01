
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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppUserRepository appUserRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            AppUserRepository appUserRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository) {

        this.prescriptionRepository = prescriptionRepository;
        this.appUserRepository = appUserRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public PrescriptionResponse createPrescription(
            PrescriptionRequest request, String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException(
                    "Only doctors can create prescriptions");
        }

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Doctor profile not found"));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Patient not found"));

        boolean hasValidAppointment =
                appointmentRepository.existsByDoctorIdAndPatientIdAndStatusIn(
                        doctor.getId(),
                        patient.getId(),
                        List.of(
                                AppointmentStatus.CONFIRMED,
                                AppointmentStatus.COMPLETED
                        )
                );

        if (!hasValidAppointment) {
            throw new IllegalArgumentException(
                    "You can create a prescription only for patients "
                            + "with a confirmed or completed appointment");
        }

        Prescription prescription = new Prescription();
        prescription.setDoctor(doctor);
        prescription.setPatient(patient);
        prescription.setMedicineName(request.getMedicineName());
        prescription.setDosage(request.getDosage());
        prescription.setFrequency(request.getFrequency());
        prescription.setDurationDays(request.getDurationDays());
        prescription.setInstructions(request.getInstructions());

        return mapToResponse(prescriptionRepository.save(prescription));
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getMyPrescriptions(String email) {

        return prescriptionRepository.findByPatientUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getDoctorPrescriptions(String email) {

        return prescriptionRepository.findByDoctorUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PrescriptionResponse mapToResponse(Prescription prescription) {

        return new PrescriptionResponse(
                prescription.getId(),
                prescription.getPatient().getId(),
                prescription.getPatient().getUser().getFullName(),
                prescription.getDoctor().getId(),
                prescription.getDoctor().getUser().getFullName(),
                prescription.getMedicineName(),
                prescription.getDosage(),
                prescription.getFrequency(),
                prescription.getDurationDays(),
                prescription.getInstructions(),
                prescription.getPrescribedDate(),
                prescription.getCreatedAt()
        );
    }
}
