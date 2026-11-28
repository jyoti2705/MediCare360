package com.medicare360.billing.controller;

import com.medicare360.billing.dto.BillPaymentRequest;
import com.medicare360.billing.dto.BillRequest;
import com.medicare360.billing.dto.BillResponse;
import com.medicare360.billing.service.BillService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    // Admin creates a bill
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BillResponse> createBill(
            @Valid @RequestBody BillRequest request,
            Authentication authentication) {

        BillResponse response =
                billService.createBill(request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Patient views their own bills
    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<BillResponse>> getMyBills(
            Authentication authentication) {

        return ResponseEntity.ok(
                billService.getMyBills(authentication.getName()));
    }

    // Admin views all bills
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<BillResponse>> getAllBills(
            Authentication authentication) {

        return ResponseEntity.ok(
                billService.getAllBills(authentication.getName()));
    }

    // Admin marks a bill as paid
    @PutMapping("/{billId}/payment")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BillResponse> markBillAsPaid(
            @PathVariable Long billId,
            @Valid @RequestBody BillPaymentRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                billService.markBillAsPaid(
                        billId, request, authentication.getName()));
    }
}