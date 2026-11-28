
package com.medicare360.auth.service;

import com.medicare360.auth.dto.LoginRequest;
import com.medicare360.auth.dto.LoginResponse;
import com.medicare360.auth.dto.RegisterRequest;
import com.medicare360.auth.dto.RegisterResponse;
import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Constructor injection
    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Patient Registration
    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        // Check whether email already exists
        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        // Create a new user
        AppUser user = new AppUser();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        // Public registration always creates a PATIENT
        user.setRole(UserRole.PATIENT);

        user.setEnabled(true);

        // Save user in MySQL
        AppUser savedUser = appUserRepository.save(user);

        // Return response without password
        return new RegisterResponse(
                "Registration successful",
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }

    // User Login
    public LoginResponse login(LoginRequest request) {

        // Find user using email
        AppUser user = appUserRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"));

        // Verify entered password against BCrypt hash
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password");
        }

        // Check whether account is enabled
        if (!user.isEnabled()) {
            throw new IllegalArgumentException(
                    "User account is disabled");
        }

        // Generate JWT token
        String token = jwtService.generateToken(user.getEmail());

        // Return login response
        return new LoginResponse(
                "Login successful",
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
