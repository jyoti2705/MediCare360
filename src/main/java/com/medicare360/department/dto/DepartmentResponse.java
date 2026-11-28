
package com.medicare360.department.dto;

import java.time.LocalDateTime;

public class DepartmentResponse {

    private Long departmentId;
    private String name;
    private String description;
    private Boolean active;
    private LocalDateTime createdAt;

    public DepartmentResponse(
            Long departmentId,
            String name,
            String description,
            Boolean active,
            LocalDateTime createdAt) {

        this.departmentId = departmentId;
        this.name = name;
        this.description = description;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Boolean getActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
