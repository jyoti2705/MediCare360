
package com.medicare360.medicalrecord.dto;

import java.time.LocalDateTime;

public class MedicalRecordResponse {

    private Long recordId;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String diagnosis;
    private String symptoms;
    private String treatment;
    private String notes;
    private LocalDateTime recordDate;
    private LocalDateTime createdAt;

    public MedicalRecordResponse(
            Long recordId,
            Long patientId,
            String patientName,
            Long doctorId,
            String doctorName,
            String diagnosis,
            String symptoms,
            String treatment,
            String notes,
            LocalDateTime recordDate,
            LocalDateTime createdAt) {

        this.recordId = recordId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.diagnosis = diagnosis;
        this.symptoms = symptoms;
        this.treatment = treatment;
        this.notes = notes;
        this.recordDate = recordDate;
        this.createdAt = createdAt;
    }

    public Long getRecordId() {
        return recordId;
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

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public String getTreatment() {
        return treatment;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getRecordDate() {
        return recordDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
