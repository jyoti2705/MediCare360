
package com.medicare360.patient.service;

import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.patient.dto.PatientRequest;
import com.medicare360.patient.dto.PatientResponse;
import com.medicare360.patient.entity.Patient;
import com.medicare360.patient.repository.PatientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppUserRepository appUserRepository;

    public PatientService(
            PatientRepository patientRepository,
            AppUserRepository appUserRepository) {
        this.patientRepository = patientRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public PatientResponse createProfile(
            PatientRequest request, String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.PATIENT) {
            throw new IllegalArgumentException(
                    "Only patients can create patient profiles");
        }

        if (patientRepository.existsByUserId(user.getId())) {
            throw new IllegalArgumentException(
                    "Patient profile already exists");
        }

        Patient patient = new Patient();

        patient.setUser(user);
        patient.setGender(request.getGender());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setAddress(request.getAddress());

        Patient savedPatient = patientRepository.save(patient);

        return mapToResponse(savedPatient);
    }

    @Transactional(readOnly = true)
    public PatientResponse getMyProfile(String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Patient profile not found"));

        return mapToResponse(patient);
    }

    @Transactional
    public PatientResponse updateProfile(
            PatientRequest request, String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Patient profile not found"));

        patient.setGender(request.getGender());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setAddress(request.getAddress());

        Patient updatedPatient = patientRepository.save(patient);

        return mapToResponse(updatedPatient);
    }

    private PatientResponse mapToResponse(Patient patient) {

        return new PatientResponse(
                patient.getId(),
                patient.getUser().getId(),
                patient.getUser().getFullName(),
                patient.getUser().getEmail(),
                patient.getGender(),
                patient.getDateOfBirth(),
                patient.getBloodGroup(),
                patient.getPhoneNumber(),
                patient.getAddress(),
                patient.getCreatedAt()
        );
    }
}
