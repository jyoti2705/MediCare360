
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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final AppUserRepository appUserRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public MedicalRecordService(
            MedicalRecordRepository medicalRecordRepository,
            AppUserRepository appUserRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository) {

        this.medicalRecordRepository = medicalRecordRepository;
        this.appUserRepository = appUserRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public MedicalRecordResponse createRecord(
            MedicalRecordRequest request, String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException(
                    "Only doctors can create medical records");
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
                    "You can create a medical record only for patients "
                            + "with a confirmed or completed appointment");
        }

        MedicalRecord record = new MedicalRecord();
        record.setDoctor(doctor);
        record.setPatient(patient);
        record.setDiagnosis(request.getDiagnosis());
        record.setSymptoms(request.getSymptoms());
        record.setTreatment(request.getTreatment());
        record.setNotes(request.getNotes());

        return mapToResponse(medicalRecordRepository.save(record));
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getMyRecords(String email) {

        return medicalRecordRepository.findByPatientUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getDoctorRecords(String email) {

        return medicalRecordRepository.findByDoctorUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private MedicalRecordResponse mapToResponse(MedicalRecord record) {

        return new MedicalRecordResponse(
                record.getId(),
                record.getPatient().getId(),
                record.getPatient().getUser().getFullName(),
                record.getDoctor().getId(),
                record.getDoctor().getUser().getFullName(),
                record.getDiagnosis(),
                record.getSymptoms(),
                record.getTreatment(),
                record.getNotes(),
                record.getRecordDate(),
                record.getCreatedAt()
        );
    }
}
