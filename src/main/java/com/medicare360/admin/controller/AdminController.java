
package com.medicare360.admin.controller;

import com.medicare360.admin.dto.DoctorAccountRequest;
import com.medicare360.admin.dto.DoctorAccountResponse;
import com.medicare360.admin.service.AdminService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/doctors")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DoctorAccountResponse> createDoctorAccount(
            @Valid @RequestBody DoctorAccountRequest request) {

        DoctorAccountResponse response =
                adminService.createDoctorAccount(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
