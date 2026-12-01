
package com.medicare360.laboratory.service;

import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.appointment.enums.AppointmentStatus;
import com.medicare360.appointment.repository.AppointmentRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.doctor.entity.Doctor;
import com.medicare360.doctor.repository.DoctorRepository;
import com.medicare360.laboratory.dto.LabTestRequest;
import com.medicare360.laboratory.dto.LabTestResponse;
import com.medicare360.laboratory.dto.LabTestUpdateRequest;
import com.medicare360.laboratory.entity.LabTest;
import com.medicare360.laboratory.repository.LabTestRepository;
import com.medicare360.patient.entity.Patient;
import com.medicare360.patient.repository.PatientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class LabTestService {

    private final LabTestRepository labTestRepository;
    private final AppUserRepository appUserRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public LabTestService(
            LabTestRepository labTestRepository,
            AppUserRepository appUserRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository) {

        this.labTestRepository = labTestRepository;
        this.appUserRepository = appUserRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public LabTestResponse createTest(LabTestRequest request, String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException("Only doctors can order lab tests");
        }

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));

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
                    "You can order lab tests only for patients "
                            + "with a confirmed or completed appointment");
        }

        LabTest test = new LabTest();
        test.setPatient(patient);
        test.setDoctor(doctor);
        test.setTestName(request.getTestName());
        test.setDescription(request.getDescription());

        return mapToResponse(labTestRepository.save(test));
    }

    @Transactional(readOnly = true)
    public List<LabTestResponse> getMyTests(String email) {

        return labTestRepository.findByPatientUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LabTestResponse> getDoctorTests(String email) {

        return labTestRepository.findByDoctorUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public LabTestResponse updateTestResult(
            Long testId, LabTestUpdateRequest request, String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException("Only doctors can update lab results");
        }

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));

        LabTest test = labTestRepository.findById(testId)
                .orElseThrow(() -> new IllegalArgumentException("Lab test not found"));

        if (!test.getDoctor().getId().equals(doctor.getId())) {
            throw new IllegalArgumentException("You cannot update another doctor's lab test");
        }

        Set<String> allowedStatuses = Set.of("ORDERED", "IN_PROGRESS", "COMPLETED");

        if (!allowedStatuses.contains(request.getStatus())) {
            throw new IllegalArgumentException("Invalid lab test status");
        }

        test.setResult(request.getResult());
        test.setStatus(request.getStatus());

        return mapToResponse(labTestRepository.save(test));
    }

    private LabTestResponse mapToResponse(LabTest test) {

        return new LabTestResponse(
                test.getId(),
                test.getPatient().getId(),
                test.getPatient().getUser().getFullName(),
                test.getDoctor().getId(),
                test.getDoctor().getUser().getFullName(),
                test.getTestName(),
                test.getDescription(),
                test.getResult(),
                test.getStatus(),
                test.getTestDate(),
                test.getCreatedAt()
        );
    }
}
