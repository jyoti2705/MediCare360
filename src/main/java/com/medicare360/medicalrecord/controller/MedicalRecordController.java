
package com.medicare360.medicalrecord.controller;

import com.medicare360.medicalrecord.dto.MedicalRecordRequest;
import com.medicare360.medicalrecord.dto.MedicalRecordResponse;
import com.medicare360.medicalrecord.service.MedicalRecordService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<MedicalRecordResponse> createRecord(
            @Valid @RequestBody MedicalRecordRequest request,
            Authentication authentication) {

        MedicalRecordResponse response =
                medicalRecordService.createRecord(request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<MedicalRecordResponse>> getMyRecords(
            Authentication authentication) {

        return ResponseEntity.ok(
                medicalRecordService.getMyRecords(authentication.getName()));
    }

    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<MedicalRecordResponse>> getDoctorRecords(
            Authentication authentication) {

        return ResponseEntity.ok(
                medicalRecordService.getDoctorRecords(authentication.getName()));
    }
}
