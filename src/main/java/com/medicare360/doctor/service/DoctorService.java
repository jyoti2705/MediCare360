
package com.medicare360.doctor.service;

import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.doctor.dto.DoctorRequest;
import com.medicare360.doctor.dto.DoctorResponse;
import com.medicare360.doctor.entity.Doctor;
import com.medicare360.doctor.repository.DoctorRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppUserRepository appUserRepository;

    public DoctorService(
            DoctorRepository doctorRepository,
            AppUserRepository appUserRepository) {
        this.doctorRepository = doctorRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public DoctorResponse createProfile(
            DoctorRequest request, String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException(
                    "Only doctors can create doctor profiles");
        }

        if (doctorRepository.existsByUserId(user.getId())) {
            throw new IllegalArgumentException(
                    "Doctor profile already exists");
        }

        Doctor doctor = new Doctor();

        doctor.setUser(user);
        doctor.setSpecialization(request.getSpecialization());
        doctor.setQualification(request.getQualification());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setPhoneNumber(request.getPhoneNumber());
        doctor.setConsultationFee(request.getConsultationFee());

        Doctor savedDoctor = doctorRepository.save(doctor);

        return mapToResponse(savedDoctor);
    }

    @Transactional(readOnly = true)
    public DoctorResponse getMyProfile(String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found: " + email));

        Optional<Doctor> doctorOptional =
                doctorRepository.findByUserId(user.getId());

        Doctor doctor = doctorOptional.orElseThrow(() ->
                new IllegalArgumentException(
                        "Doctor profile not found for User ID: "
                                + user.getId()));

        return mapToResponse(doctor);
    }

    @Transactional
    public DoctorResponse updateProfile(
            DoctorRequest request, String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Doctor profile not found"));

        doctor.setSpecialization(request.getSpecialization());
        doctor.setQualification(request.getQualification());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setPhoneNumber(request.getPhoneNumber());
        doctor.setConsultationFee(request.getConsultationFee());

        Doctor updatedDoctor = doctorRepository.save(doctor);

        return mapToResponse(updatedDoctor);
    }

    @Transactional(readOnly = true)
    public Page<DoctorResponse> getAllDoctors(Pageable pageable) {

        return doctorRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(Long doctorId) {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Doctor not found"));

        return mapToResponse(doctor);
    }

    private DoctorResponse mapToResponse(Doctor doctor) {

        return new DoctorResponse(
                doctor.getId(),
                doctor.getUser().getId(),
                doctor.getUser().getFullName(),
                doctor.getUser().getEmail(),
                doctor.getSpecialization(),
                doctor.getQualification(),
                doctor.getExperienceYears(),
                doctor.getPhoneNumber(),
                doctor.getConsultationFee(),
                doctor.getAvailable(),
                doctor.getCreatedAt()
        );
    }
}
