
package com.medicare360.appointment.controller;

import com.medicare360.appointment.dto.AppointmentRequest;
import com.medicare360.appointment.dto.AppointmentResponse;
import com.medicare360.appointment.dto.AppointmentStatusRequest;
import com.medicare360.appointment.service.AppointmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(
            AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Patient books an appointment
    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody AppointmentRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        AppointmentResponse response =
                appointmentService.bookAppointment(request, email);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Patient views their own appointments
    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments(
            Authentication authentication) {

        String email = authentication.getName();

        List<AppointmentResponse> appointments =
                appointmentService.getMyAppointments(email);

        return ResponseEntity.ok(appointments);
    }

    // Patient cancels their own appointment
    @PutMapping("/{appointmentId}/cancel")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<AppointmentResponse> cancelAppointment(
            @PathVariable Long appointmentId,
            Authentication authentication) {

        String email = authentication.getName();

        AppointmentResponse response =
                appointmentService.cancelAppointment(
                        appointmentId, email);

        return ResponseEntity.ok(response);
    }

    // Doctor views their assigned appointments
    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<AppointmentResponse>> getDoctorAppointments(
            Authentication authentication) {

        String email = authentication.getName();

        List<AppointmentResponse> appointments =
                appointmentService.getDoctorAppointments(email);

        return ResponseEntity.ok(appointments);
    }

    // Doctor confirms or rejects an appointment
    @PutMapping("/{appointmentId}/status")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<AppointmentResponse> updateAppointmentStatus(
            @PathVariable Long appointmentId,
            @Valid @RequestBody AppointmentStatusRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        AppointmentResponse response =
                appointmentService.updateAppointmentStatus(
                        appointmentId,
                        request.getStatus(),
                        email
                );

        return ResponseEntity.ok(response);
    }
}
