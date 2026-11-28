
package com.medicare360.laboratory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LabTestUpdateRequest {

    @NotBlank(message = "Test result is required")
    @Size(max = 1000)
    private String result;

    @NotBlank(message = "Test status is required")
    private String status;

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
