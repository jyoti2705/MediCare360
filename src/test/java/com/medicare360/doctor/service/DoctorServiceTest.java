
package com.medicare360.doctor.service;

import com.medicare360.auth.entity.AppUser;
import com.medicare360.auth.repository.AppUserRepository;
import com.medicare360.common.enums.UserRole;
import com.medicare360.doctor.dto.DoctorRequest;
import com.medicare360.doctor.dto.DoctorResponse;
import com.medicare360.doctor.entity.Doctor;
import com.medicare360.doctor.repository.DoctorRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private DoctorService doctorService;

    private AppUser createDoctorUser() {
        AppUser user = new AppUser();
        user.setId(1L);
        user.setFullName("Rahul Sharma");
        user.setEmail("rahul@gmail.com");
        user.setRole(UserRole.DOCTOR);
        return user;
    }

    private DoctorRequest createDoctorRequest() {
        DoctorRequest request = new DoctorRequest();
        request.setSpecialization("Cardiology");
        request.setQualification("MBBS, MD");
        request.setExperienceYears(8);
        request.setPhoneNumber("9876543210");
        request.setConsultationFee(new BigDecimal("800.00"));
        return request;
    }

    @Test
    void createProfileSuccessfully() {

        AppUser user = createDoctorUser();
        DoctorRequest request = createDoctorRequest();

        when(appUserRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.existsByUserId(1L))
                .thenReturn(false);

        when(doctorRepository.save(any(Doctor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DoctorResponse response =
                doctorService.createProfile(request, "rahul@gmail.com");

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("Rahul Sharma", response.getFullName());
        assertEquals("Cardiology", response.getSpecialization());
        assertEquals("MBBS, MD", response.getQualification());
        assertEquals(8, response.getExperienceYears());
        assertEquals(new BigDecimal("800.00"),
                response.getConsultationFee());
        assertEquals(true, response.getAvailable());

        verify(doctorRepository).save(any(Doctor.class));
    }

    @Test
    void createProfileShouldThrowWhenUserNotFound() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> doctorService.createProfile(
                        createDoctorRequest(), "unknown@gmail.com")
        );

        assertEquals("User not found", exception.getMessage());

        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    void createProfileShouldRejectNonDoctorRole() {

        AppUser user = createDoctorUser();
        user.setRole(UserRole.PATIENT);

        when(appUserRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> doctorService.createProfile(
                        createDoctorRequest(), "rahul@gmail.com")
        );

        assertEquals(
                "Only doctors can create doctor profiles",
                exception.getMessage()
        );

        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    void createProfileShouldRejectDuplicateProfile() {

        AppUser user = createDoctorUser();

        when(appUserRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.existsByUserId(1L))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> doctorService.createProfile(
                        createDoctorRequest(), "rahul@gmail.com")
        );

        assertEquals(
                "Doctor profile already exists",
                exception.getMessage()
        );

        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    void getMyProfileSuccessfully() {

        AppUser user = createDoctorUser();

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialization("Cardiology");
        doctor.setQualification("MBBS, MD");
        doctor.setExperienceYears(8);
        doctor.setPhoneNumber("9876543210");
        doctor.setConsultationFee(new BigDecimal("800.00"));
        doctor.setAvailable(true);

        when(appUserRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        DoctorResponse response =
                doctorService.getMyProfile("rahul@gmail.com");

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("Rahul Sharma", response.getFullName());
        assertEquals("Cardiology", response.getSpecialization());
        assertEquals("MBBS, MD", response.getQualification());
        assertEquals(8, response.getExperienceYears());
        assertEquals(new BigDecimal("800.00"),
                response.getConsultationFee());
        assertEquals(true, response.getAvailable());
    }

    @Test
    void getMyProfileShouldThrowWhenUserNotFound() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> doctorService.getMyProfile("unknown@gmail.com")
        );

        assertEquals(
                "User not found: unknown@gmail.com",
                exception.getMessage()
        );
    }

    @Test
    void getMyProfileShouldThrowWhenDoctorProfileNotFound() {

        AppUser user = createDoctorUser();

        when(appUserRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> doctorService.getMyProfile("rahul@gmail.com")
        );

        assertEquals(
                "Doctor profile not found for User ID: 1",
                exception.getMessage()
        );
    }

    @Test
    void updateProfileSuccessfully() {

        AppUser user = createDoctorUser();

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialization("General Medicine");
        doctor.setQualification("MBBS");
        doctor.setExperienceYears(5);

        DoctorRequest request = createDoctorRequest();

        when(appUserRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.of(doctor));

        when(doctorRepository.save(any(Doctor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DoctorResponse response =
                doctorService.updateProfile(request, "rahul@gmail.com");

        assertNotNull(response);
        assertEquals("Cardiology", response.getSpecialization());
        assertEquals("MBBS, MD", response.getQualification());
        assertEquals(8, response.getExperienceYears());
        assertEquals("9876543210", response.getPhoneNumber());
        assertEquals(new BigDecimal("800.00"),
                response.getConsultationFee());

        verify(doctorRepository).save(doctor);
    }

    @Test
    void updateProfileShouldThrowWhenDoctorProfileNotFound() {

        AppUser user = createDoctorUser();

        when(appUserRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> doctorService.updateProfile(
                        createDoctorRequest(), "rahul@gmail.com")
        );

        assertEquals("Doctor profile not found", exception.getMessage());

        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    void getAllDoctorsSuccessfully() {

        AppUser user = createDoctorUser();

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialization("Cardiology");
        doctor.setQualification("MBBS, MD");
        doctor.setExperienceYears(8);
        doctor.setPhoneNumber("9876543210");
        doctor.setConsultationFee(new BigDecimal("800.00"));
        doctor.setAvailable(true);

        Pageable pageable = PageRequest.of(0, 10);

        Page<Doctor> doctorPage = new PageImpl<>(
                java.util.List.of(doctor), pageable, 1
        );

        when(doctorRepository.findAll(pageable))
                .thenReturn(doctorPage);

        Page<DoctorResponse> response =
                doctorService.getAllDoctors(pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getContent().size());
        assertEquals("Cardiology",
                response.getContent().get(0).getSpecialization());
        assertEquals("Rahul Sharma",
                response.getContent().get(0).getFullName());
    }

    @Test
    void getDoctorByIdSuccessfully() {

        AppUser user = createDoctorUser();

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialization("Cardiology");
        doctor.setQualification("MBBS, MD");
        doctor.setExperienceYears(8);
        doctor.setConsultationFee(new BigDecimal("800.00"));
        doctor.setAvailable(true);

        when(doctorRepository.findById(1L))
                .thenReturn(Optional.of(doctor));

        DoctorResponse response = doctorService.getDoctorById(1L);

        assertNotNull(response);
        assertEquals("Rahul Sharma", response.getFullName());
        assertEquals("Cardiology", response.getSpecialization());
        assertEquals("MBBS, MD", response.getQualification());
    }

    @Test
    void getDoctorByIdShouldThrowWhenDoctorNotFound() {

        when(doctorRepository.findById(99L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> doctorService.getDoctorById(99L)
        );

        assertEquals("Doctor not found", exception.getMessage());
    }

}
