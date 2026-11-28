package com.medicare360.billing.service;

import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.billing.dto.BillPaymentRequest;
import com.medicare360.billing.dto.BillRequest;
import com.medicare360.billing.dto.BillResponse;
import com.medicare360.billing.entity.Bill;
import com.medicare360.billing.repository.BillRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.patient.entity.Patient;
import com.medicare360.patient.repository.PatientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BillService {

    private final BillRepository billRepository;
    private final PatientRepository patientRepository;
    private final AppUserRepository appUserRepository;

    public BillService(
            BillRepository billRepository,
            PatientRepository patientRepository,
            AppUserRepository appUserRepository) {
        this.billRepository = billRepository;
        this.patientRepository = patientRepository;
        this.appUserRepository = appUserRepository;
    }

    private void verifyAdmin(String email) {
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Only admin can perform this operation");
        }
    }

    @Transactional
    public BillResponse createBill(BillRequest request, String email) {
        verifyAdmin(email);

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));

        Bill bill = new Bill();
        bill.setPatient(patient);
        bill.setAmount(request.getAmount());
        bill.setDescription(request.getDescription());
        bill.setPaymentStatus("PENDING");
        bill.setDueDate(request.getDueDate());

        return mapToResponse(billRepository.save(bill));
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getMyBills(String email) {
        return billRepository.findByPatientUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getAllBills(String email) {
        verifyAdmin(email);

        return billRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public BillResponse markBillAsPaid(
            Long billId,
            BillPaymentRequest request,
            String email) {

        verifyAdmin(email);

        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found"));

        if ("PAID".equals(bill.getPaymentStatus())) {
            throw new IllegalArgumentException("Bill is already paid");
        }

        bill.setPaymentStatus("PAID");
        bill.setPaymentMethod(request.getPaymentMethod());
        bill.setPaidAt(LocalDateTime.now());

        return mapToResponse(billRepository.save(bill));
    }

    private BillResponse mapToResponse(Bill bill) {
        BillResponse response = new BillResponse();

        response.setBillId(bill.getId());
        response.setPatientId(bill.getPatient().getId());
        response.setPatientName(bill.getPatient().getUser().getFullName());
        response.setAmount(bill.getAmount());
        response.setDescription(bill.getDescription());
        response.setPaymentStatus(bill.getPaymentStatus());
        response.setPaymentMethod(bill.getPaymentMethod());
        response.setDueDate(bill.getDueDate());
        response.setPaidAt(bill.getPaidAt());
        response.setCreatedAt(bill.getCreatedAt());

        return response;
    }
}