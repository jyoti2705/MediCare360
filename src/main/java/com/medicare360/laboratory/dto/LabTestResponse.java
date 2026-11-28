
package com.medicare360.laboratory.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LabTestResponse {

    private Long testId;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String testName;
    private String description;
    private String result;
    private String status;
    private LocalDate testDate;
    private LocalDateTime createdAt;

    public LabTestResponse(
            Long testId,
            Long patientId,
            String patientName,
            Long doctorId,
            String doctorName,
            String testName,
            String description,
            String result,
            String status,
            LocalDate testDate,
            LocalDateTime createdAt) {

        this.testId = testId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.testName = testName;
        this.description = description;
        this.result = result;
        this.status = status;
        this.testDate = testDate;
        this.createdAt = createdAt;
    }

    public Long getTestId() {
        return testId;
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

    public String getTestName() {
        return testName;
    }

    public String getDescription() {
        return description;
    }

    public String getResult() {
        return result;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getTestDate() {
        return testDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
