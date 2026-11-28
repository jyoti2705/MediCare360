
package com.medicare360.patient.controller;

import com.medicare360.patient.dto.PatientRequest;
import com.medicare360.patient.dto.PatientResponse;
import com.medicare360.patient.service.PatientService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping("/profile")
    public ResponseEntity<PatientResponse> createProfile(
            @Valid @RequestBody PatientRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        PatientResponse response =
                patientService.createProfile(request, email);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<PatientResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        PatientResponse response =
                patientService.getMyProfile(email);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<PatientResponse> updateProfile(
            @Valid @RequestBody PatientRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        PatientResponse response =
                patientService.updateProfile(request, email);

        return ResponseEntity.ok(response);
    }
}
