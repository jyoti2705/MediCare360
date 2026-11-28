
package com.medicare360.billing.service;

import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.billing.dto.BillPaymentRequest;
import com.medicare360.billing.dto.BillRequest;
import com.medicare360.billing.entity.Bill;
import com.medicare360.billing.repository.BillRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.patient.entity.Patient;
import com.medicare360.patient.repository.PatientRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillServiceTest {

    @Mock
    private BillRepository billRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private BillService billService;

    @Test
    void createBillSuccessfully() {

        AppUser admin = createUser(1L, "admin@gmail.com", UserRole.ADMIN);
        Patient patient = createPatient();

        when(appUserRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));
        when(patientRepository.findById(20L))
                .thenReturn(Optional.of(patient));
        when(billRepository.save(any(Bill.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = billService.createBill(createBillRequest(), "admin@gmail.com");

        assertEquals(20L, response.getPatientId());
        assertEquals("Patient One", response.getPatientName());
        assertEquals(new BigDecimal("1500.00"), response.getAmount());
        assertEquals("Consultation charges", response.getDescription());
        assertEquals("PENDING", response.getPaymentStatus());

        verify(billRepository).save(any(Bill.class));
    }

    @Test
    void createBillShouldThrowWhenUserNotFound() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> billService.createBill(
                        createBillRequest(), "unknown@gmail.com"));
    }

    @Test
    void createBillShouldRejectNonAdminUser() {

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> billService.createBill(
                        createBillRequest(), "patient@gmail.com"));

        assertEquals("Only admin can perform this operation",
                exception.getMessage());
    }

    @Test
    void createBillShouldThrowWhenPatientNotFound() {

        AppUser admin = createUser(1L, "admin@gmail.com", UserRole.ADMIN);

        when(appUserRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));
        when(patientRepository.findById(20L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> billService.createBill(
                        createBillRequest(), "admin@gmail.com"));
    }

    @Test
    void getMyBillsShouldReturnBills() {

        Bill bill = createBill();

        when(billRepository.findByPatientUserEmail("patient@gmail.com"))
                .thenReturn(List.of(bill));

        var response = billService.getMyBills("patient@gmail.com");

        assertEquals(1, response.size());
        assertEquals(new BigDecimal("1500.00"), response.get(0).getAmount());
        assertEquals("Patient One", response.get(0).getPatientName());
    }

    @Test
    void getMyBillsShouldReturnEmptyList() {

        when(billRepository.findByPatientUserEmail("patient@gmail.com"))
                .thenReturn(List.of());

        var response = billService.getMyBills("patient@gmail.com");

        assertTrue(response.isEmpty());
    }


    @Test
    void getAllBillsShouldReturnBillsForAdmin() {

        AppUser admin = createUser(1L, "admin@gmail.com", UserRole.ADMIN);
        Bill bill = createBill();

        when(appUserRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));
        when(billRepository.findAll())
                .thenReturn(List.of(bill));

        var response = billService.getAllBills("admin@gmail.com");

        assertEquals(1, response.size());
        assertEquals("Consultation charges", response.get(0).getDescription());
    }


    @Test
    void getAllBillsShouldRejectNonAdminUser() {

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));

        assertThrows(IllegalArgumentException.class,
                () -> billService.getAllBills("patient@gmail.com"));

        verify(billRepository, never()).findAll();
    }

    @Test
    void getAllBillsShouldThrowWhenUserNotFound() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> billService.getAllBills("unknown@gmail.com"));
    }

    @Test
    void markBillAsPaidSuccessfully() {

        AppUser admin = createUser(1L, "admin@gmail.com", UserRole.ADMIN);
        Bill bill = createBill();

        BillPaymentRequest request = createPaymentRequest("UPI");

        when(appUserRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));
        when(billRepository.findById(100L))
                .thenReturn(Optional.of(bill));
        when(billRepository.save(bill)).thenReturn(bill);

        var response = billService.markBillAsPaid(
                100L, request, "admin@gmail.com");

        assertEquals("PAID", response.getPaymentStatus());
        assertEquals("UPI", response.getPaymentMethod());
        assertNotNull(response.getPaidAt());

        verify(billRepository).save(bill);
    }

    @Test
    void markBillAsPaidShouldThrowWhenBillNotFound() {

        AppUser admin = createUser(1L, "admin@gmail.com", UserRole.ADMIN);

        when(appUserRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));
        when(billRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> billService.markBillAsPaid(
                        100L, createPaymentRequest("UPI"),
                        "admin@gmail.com"));
    }

    @Test
    void markBillAsPaidShouldRejectAlreadyPaidBill() {

        AppUser admin = createUser(1L, "admin@gmail.com", UserRole.ADMIN);
        Bill bill = createBill();
        bill.setPaymentStatus("PAID");

        when(appUserRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));
        when(billRepository.findById(100L))
                .thenReturn(Optional.of(bill));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> billService.markBillAsPaid(
                        100L, createPaymentRequest("UPI"),
                        "admin@gmail.com"));

        assertEquals("Bill is already paid", exception.getMessage());

        verify(billRepository, never()).save(any(Bill.class));
    }

    @Test
    void markBillAsPaidShouldRejectNonAdminUser() {

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        when(appUserRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(patientUser));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> billService.markBillAsPaid(
                        100L, createPaymentRequest("UPI"),
                        "patient@gmail.com"));

        assertEquals("Only admin can perform this operation",
                exception.getMessage());

        verify(billRepository, never()).findById(any());
    }

    private BillRequest createBillRequest() {

        BillRequest request = new BillRequest();
        request.setPatientId(20L);
        request.setAmount(new BigDecimal("1500.00"));
        request.setDescription("Consultation charges");
        request.setDueDate(LocalDate.now().plusDays(7));

        return request;
    }

    private BillPaymentRequest createPaymentRequest(String method) {

        BillPaymentRequest request = new BillPaymentRequest();
        request.setPaymentMethod(method);

        return request;
    }

    private AppUser createUser(Long id, String email, UserRole role) {

        AppUser user = new AppUser();
        user.setId(id);
        user.setEmail(email);
        user.setRole(role);
        user.setFullName(role == UserRole.ADMIN ? "Admin One" : "Patient One");

        return user;
    }

    private Patient createPatient() {

        Patient patient = mock(Patient.class);

        AppUser patientUser = createUser(
                2L, "patient@gmail.com", UserRole.PATIENT);

        lenient().when(patient.getId()).thenReturn(20L);
        lenient().when(patient.getUser()).thenReturn(patientUser);

        return patient;
    }

    private Bill createBill() {

        Bill bill = new Bill();
        bill.setPatient(createPatient());
        bill.setAmount(new BigDecimal("1500.00"));
        bill.setDescription("Consultation charges");
        bill.setPaymentStatus("PENDING");
        bill.setDueDate(LocalDate.now().plusDays(7));

        return bill;
    }
}
