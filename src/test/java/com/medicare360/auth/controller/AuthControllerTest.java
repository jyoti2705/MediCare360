
package com.medicare360.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medicare360.auth.dto.LoginRequest;
import com.medicare360.auth.dto.LoginResponse;
import com.medicare360.auth.dto.RegisterRequest;
import com.medicare360.auth.dto.RegisterResponse;
import com.medicare360.auth.service.AuthService;
import com.medicare360.security.JwtService;
import com.medicare360.security.CustomUserDetailsService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void registerShouldReturnCreatedResponse() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setFullName("Jyoti Achary");
        request.setEmail("patient@gmail.com");
        request.setPassword("password123");

        RegisterResponse response = new RegisterResponse(
                "Registration successful",
                1L,
                "Jyoti Achary",
                "patient@gmail.com",
                "PATIENT"
        );

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Registration successful"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.email").value("patient@gmail.com"))
                .andExpect(jsonPath("$.role").value("PATIENT"));

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    void registerShouldReturnBadRequestForInvalidEmail() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setFullName("Jyoti Achary");
        request.setEmail("invalid-email");
        request.setPassword("password123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any(RegisterRequest.class));
    }

    @Test
    void registerShouldReturnBadRequestForShortPassword() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setFullName("Jyoti Achary");
        request.setEmail("patient@gmail.com");
        request.setPassword("123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any(RegisterRequest.class));
    }

    @Test
    void loginShouldReturnSuccessfulResponse() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("patient@gmail.com");
        request.setPassword("password123");

        LoginResponse response = new LoginResponse(
                "Login successful",
                "mock-jwt-token",
                1L,
                "Jyoti Achary",
                "patient@gmail.com",
                "PATIENT"
        );

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.email").value("patient@gmail.com"));

        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    void loginShouldReturnBadRequestForInvalidEmail() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("invalid-email");
        request.setPassword("password123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).login(any(LoginRequest.class));
    }

    @Test
    void loginShouldReturnBadRequestForMissingPassword() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("patient@gmail.com");
        request.setPassword("");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).login(any(LoginRequest.class));
    }
}
