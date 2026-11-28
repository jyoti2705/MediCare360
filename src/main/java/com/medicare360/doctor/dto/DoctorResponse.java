
package com.medicare360.doctor.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DoctorResponse {

    private Long doctorId;
    private Long userId;
    private String fullName;
    private String email;
    private String specialization;
    private String qualification;
    private Integer experienceYears;
    private String phoneNumber;
    private BigDecimal consultationFee;
    private Boolean available;
    private LocalDateTime createdAt;

    public DoctorResponse(
            Long doctorId,
            Long userId,
            String fullName,
            String email,
            String specialization,
            String qualification,
            Integer experienceYears,
            String phoneNumber,
            BigDecimal consultationFee,
            Boolean available,
            LocalDateTime createdAt) {

        this.doctorId = doctorId;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.specialization = specialization;
        this.qualification = qualification;
        this.experienceYears = experienceYears;
        this.phoneNumber = phoneNumber;
        this.consultationFee = consultationFee;
        this.available = available;
        this.createdAt = createdAt;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getQualification() {
        return qualification;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public Boolean getAvailable() {
        return available;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
