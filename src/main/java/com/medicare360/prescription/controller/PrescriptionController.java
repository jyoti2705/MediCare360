
package com.medicare360.prescription.controller;

import com.medicare360.prescription.dto.PrescriptionRequest;
import com.medicare360.prescription.dto.PrescriptionResponse;
import com.medicare360.prescription.service.PrescriptionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<PrescriptionResponse> createPrescription(
            @Valid @RequestBody PrescriptionRequest request,
            Authentication authentication) {

        PrescriptionResponse response =
                prescriptionService.createPrescription(
                        request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<PrescriptionResponse>> getMyPrescriptions(
            Authentication authentication) {

        return ResponseEntity.ok(
                prescriptionService.getMyPrescriptions(authentication.getName()));
    }

    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<PrescriptionResponse>> getDoctorPrescriptions(
            Authentication authentication) {

        return ResponseEntity.ok(
                prescriptionService.getDoctorPrescriptions(authentication.getName()));
    }
}
