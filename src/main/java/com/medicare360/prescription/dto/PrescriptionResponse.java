
package com.medicare360.prescription.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PrescriptionResponse {

    private Long prescriptionId;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String medicineName;
    private String dosage;
    private String frequency;
    private Integer durationDays;
    private String instructions;
    private LocalDate prescribedDate;
    private LocalDateTime createdAt;

    public PrescriptionResponse(
            Long prescriptionId,
            Long patientId,
            String patientName,
            Long doctorId,
            String doctorName,
            String medicineName,
            String dosage,
            String frequency,
            Integer durationDays,
            String instructions,
            LocalDate prescribedDate,
            LocalDateTime createdAt) {

        this.prescriptionId = prescriptionId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.instructions = instructions;
        this.prescribedDate = prescribedDate;
        this.createdAt = createdAt;
    }

    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public String getInstructions() {
        return instructions;
    }

    public LocalDate getPrescribedDate() {
        return prescribedDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
