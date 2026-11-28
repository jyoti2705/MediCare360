
package com.medicare360.patient.service;

import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.patient.dto.PatientRequest;
import com.medicare360.patient.dto.PatientResponse;
import com.medicare360.patient.entity.Patient;
import com.medicare360.patient.repository.PatientRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private PatientService patientService;

    private AppUser createPatientUser() {
        AppUser user = new AppUser();
        user.setId(1L);
        user.setFullName("Jyoti Achary");
        user.setEmail("jyoti@gmail.com");
        user.setRole(UserRole.PATIENT);
        return user;
    }

    private PatientRequest createPatientRequest() {
        PatientRequest request = new PatientRequest();
        request.setGender("Male");
        request.setDateOfBirth(LocalDate.of(1998, 5, 15));
        request.setBloodGroup("O+");
        request.setPhoneNumber("9876543210");
        request.setAddress("Hyderabad, Telangana");
        return request;
    }

    @Test
    void createProfileSuccessfully() {

        AppUser user = createPatientUser();
        PatientRequest request = createPatientRequest();

        when(appUserRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        when(patientRepository.existsByUserId(1L))
                .thenReturn(false);

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> {
                    Patient patient = invocation.getArgument(0);
                    return patient;
                });

        PatientResponse response =
                patientService.createProfile(request, "jyoti@gmail.com");

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("Jyoti Achary", response.getFullName());
        assertEquals("Male", response.getGender());
        assertEquals("O+", response.getBloodGroup());

        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void createProfileShouldThrowWhenUserNotFound() {

        PatientRequest request = createPatientRequest();

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.createProfile(
                        request, "unknown@gmail.com")
        );

        assertEquals("User not found", exception.getMessage());

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void createProfileShouldRejectNonPatientRole() {

        AppUser user = createPatientUser();
        user.setRole(UserRole.DOCTOR);

        when(appUserRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.createProfile(
                        createPatientRequest(), "jyoti@gmail.com")
        );

        assertEquals(
                "Only patients can create patient profiles",
                exception.getMessage()
        );

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void createProfileShouldRejectDuplicateProfile() {

        AppUser user = createPatientUser();

        when(appUserRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        when(patientRepository.existsByUserId(1L))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.createProfile(
                        createPatientRequest(), "jyoti@gmail.com")
        );

        assertEquals("Patient profile already exists",
                exception.getMessage());

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void getMyProfileSuccessfully() {

        AppUser user = createPatientUser();

        Patient patient = new Patient();
        patient.setUser(user);
        patient.setGender("Male");
        patient.setDateOfBirth(LocalDate.of(1998, 5, 15));
        patient.setBloodGroup("O+");
        patient.setPhoneNumber("9876543210");
        patient.setAddress("Hyderabad, Telangana");

        when(appUserRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        when(patientRepository.findByUserId(1L))
                .thenReturn(Optional.of(patient));

        PatientResponse response =
                patientService.getMyProfile("jyoti@gmail.com");

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("Jyoti Achary", response.getFullName());
        assertEquals("jyoti@gmail.com", response.getEmail());
        assertEquals("Male", response.getGender());
        assertEquals("O+", response.getBloodGroup());
    }

    @Test
    void getMyProfileShouldThrowWhenUserNotFound() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.getMyProfile("unknown@gmail.com")
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void getMyProfileShouldThrowWhenProfileNotFound() {

        AppUser user = createPatientUser();

        when(appUserRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        when(patientRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.getMyProfile("jyoti@gmail.com")
        );

        assertEquals("Patient profile not found", exception.getMessage());
    }

    @Test
    void updateProfileSuccessfully() {

        AppUser user = createPatientUser();

        Patient patient = new Patient();
        patient.setUser(user);
        patient.setGender("Male");
        patient.setBloodGroup("O+");

        PatientRequest request = createPatientRequest();

        when(appUserRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        when(patientRepository.findByUserId(1L))
                .thenReturn(Optional.of(patient));

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PatientResponse response =
                patientService.updateProfile(request, "jyoti@gmail.com");

        assertNotNull(response);
        assertEquals("Male", response.getGender());
        assertEquals("O+", response.getBloodGroup());
        assertEquals("9876543210", response.getPhoneNumber());
        assertEquals("Hyderabad, Telangana", response.getAddress());

        verify(patientRepository).save(patient);
    }

    @Test
    void updateProfileShouldThrowWhenProfileNotFound() {

        AppUser user = createPatientUser();

        when(appUserRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        when(patientRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.updateProfile(
                        createPatientRequest(), "jyoti@gmail.com")
        );

        assertEquals("Patient profile not found", exception.getMessage());

        verify(patientRepository, never()).save(any(Patient.class));
    }

}
