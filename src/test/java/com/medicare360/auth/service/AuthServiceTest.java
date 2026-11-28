
package com.medicare360.auth.service;

import com.medicare360.auth.dto.LoginRequest;
import com.medicare360.auth.dto.LoginResponse;
import com.medicare360.auth.dto.RegisterRequest;
import com.medicare360.auth.dto.RegisterResponse;
import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.security.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerSuccessfully() {

        RegisterRequest request = createRegisterRequest();

        when(appUserRepository.existsByEmail("patient@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(appUserRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> {
                    AppUser user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });

        RegisterResponse response = authService.register(request);

        assertEquals("Registration successful", response.getMessage());
        assertEquals(1L, response.getUserId());
        assertEquals("Jyoti Achary", response.getFullName());
        assertEquals("patient@gmail.com", response.getEmail());
        assertEquals("PATIENT", response.getRole());

        verify(appUserRepository).save(any(AppUser.class));
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void registerShouldRejectDuplicateEmail() {

        RegisterRequest request = createRegisterRequest();

        when(appUserRepository.existsByEmail("patient@gmail.com"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        assertEquals("Email is already registered", exception.getMessage());

        verify(appUserRepository, never()).save(any(AppUser.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void loginSuccessfully() {

        LoginRequest request = createLoginRequest();

        AppUser user = createUser();
        user.setId(1L);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken("patient@gmail.com"))
                .thenReturn("mock-jwt-token");

        LoginResponse response = authService.login(request);

        assertEquals("Login successful", response.getMessage());
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(1L, response.getUserId());
        assertEquals("Jyoti Achary", response.getFullName());
        assertEquals("patient@gmail.com", response.getEmail());
        assertEquals("PATIENT", response.getRole());

        verify(jwtService).generateToken("patient@gmail.com");
    }

    @Test
    void loginShouldThrowWhenEmailNotFound() {

        LoginRequest request = createLoginRequest();

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        assertEquals("Invalid email or password", exception.getMessage());

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void loginShouldRejectIncorrectPassword() {

        LoginRequest request = createLoginRequest();

        AppUser user = createUser();

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "encodedPassword"))
                .thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        assertEquals("Invalid email or password", exception.getMessage());

        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void loginShouldRejectDisabledAccount() {

        LoginRequest request = createLoginRequest();

        AppUser user = createUser();
        user.setEnabled(false);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "encodedPassword"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        assertEquals("User account is disabled", exception.getMessage());

        verify(jwtService, never()).generateToken(anyString());
    }

    private RegisterRequest createRegisterRequest() {

        RegisterRequest request = new RegisterRequest();
        request.setFullName("Jyoti Achary");
        request.setEmail("patient@gmail.com");
        request.setPassword("password123");

        return request;
    }

    private LoginRequest createLoginRequest() {

        LoginRequest request = new LoginRequest();
        request.setEmail("patient@gmail.com");
        request.setPassword("password123");

        return request;
    }

    private AppUser createUser() {

        AppUser user = new AppUser();
        user.setId(1L);
        user.setFullName("Jyoti Achary");
        user.setEmail("patient@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole(UserRole.PATIENT);
        user.setEnabled(true);

        return user;
    }
}
