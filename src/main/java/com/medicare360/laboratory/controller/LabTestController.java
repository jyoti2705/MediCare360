
package com.medicare360.laboratory.controller;

import com.medicare360.laboratory.dto.LabTestRequest;
import com.medicare360.laboratory.dto.LabTestResponse;
import com.medicare360.laboratory.dto.LabTestUpdateRequest;
import com.medicare360.laboratory.service.LabTestService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lab-tests")
public class LabTestController {

    private final LabTestService labTestService;

    public LabTestController(LabTestService labTestService) {
        this.labTestService = labTestService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<LabTestResponse> createTest(
            @Valid @RequestBody LabTestRequest request,
            Authentication authentication) {

        LabTestResponse response =
                labTestService.createTest(request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<LabTestResponse>> getMyTests(
            Authentication authentication) {

        return ResponseEntity.ok(
                labTestService.getMyTests(authentication.getName()));
    }

    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<LabTestResponse>> getDoctorTests(
            Authentication authentication) {

        return ResponseEntity.ok(
                labTestService.getDoctorTests(authentication.getName()));
    }

    @PutMapping("/{testId}/result")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<LabTestResponse> updateTestResult(
            @PathVariable Long testId,
            @Valid @RequestBody LabTestUpdateRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                labTestService.updateTestResult(
                        testId, request, authentication.getName()));
    }
}
