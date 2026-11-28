
package com.medicare360.doctor.controller;

import com.medicare360.doctor.dto.DoctorRequest;
import com.medicare360.doctor.dto.DoctorResponse;
import com.medicare360.doctor.service.DoctorService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping("/profile")
    public ResponseEntity<DoctorResponse> createProfile(
            @Valid @RequestBody DoctorRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        DoctorResponse response =
                doctorService.createProfile(request, email);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<DoctorResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        DoctorResponse response =
                doctorService.getMyProfile(email);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<DoctorResponse> updateProfile(
            @Valid @RequestBody DoctorRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        DoctorResponse response =
                doctorService.updateProfile(request, email);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<DoctorResponse>> getAllDoctors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (!sortBy.matches("id|experienceYears|consultationFee|createdAt")) {
            throw new IllegalArgumentException(
                    "Invalid sort field");
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<DoctorResponse> doctors =
                doctorService.getAllDoctors(pageable);

        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/{doctorId}")
    public ResponseEntity<DoctorResponse> getDoctorById(
            @PathVariable Long doctorId) {

        DoctorResponse response =
                doctorService.getDoctorById(doctorId);

        return ResponseEntity.ok(response);
    }
}
