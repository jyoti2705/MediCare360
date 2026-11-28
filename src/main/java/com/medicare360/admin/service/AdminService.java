
package com.medicare360.admin.service;

import com.medicare360.admin.dto.DoctorAccountRequest;
import com.medicare360.admin.dto.DoctorAccountResponse;
import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public DoctorAccountResponse createDoctorAccount(
            DoctorAccountRequest request) {

        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        AppUser doctor = new AppUser();

        doctor.setFullName(request.getFullName());
        doctor.setEmail(request.getEmail());
        doctor.setPassword(
                passwordEncoder.encode(request.getPassword()));
        doctor.setRole(UserRole.DOCTOR);
        doctor.setEnabled(true);

        AppUser savedDoctor = appUserRepository.save(doctor);

        return new DoctorAccountResponse(
                savedDoctor.getId(),
                savedDoctor.getFullName(),
                savedDoctor.getEmail(),
                savedDoctor.getRole().name(),
                "Doctor account created successfully"
        );
    }
}
