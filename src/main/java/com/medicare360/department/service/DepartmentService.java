
package com.medicare360.department.service;

import com.medicare360.department.dto.DepartmentRequest;
import com.medicare360.department.dto.DepartmentResponse;
import com.medicare360.department.entity.Department;
import com.medicare360.department.repository.DepartmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {

        if (departmentRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException(
                    "Department already exists");
        }

        Department department = new Department();

        department.setName(request.getName());
        department.setDescription(request.getDescription());
        department.setActive(true);

        Department savedDepartment =
                departmentRepository.save(department);

        return mapToResponse(savedDepartment);
    }

    public List<DepartmentResponse> getAllDepartments() {

        return departmentRepository.findAll()
                .stream()
                .filter(department -> Boolean.TRUE.equals(department.getActive()))
                .map(this::mapToResponse)
                .toList();
    }

    public DepartmentResponse getDepartmentById(Long departmentId) {

        Department department = departmentRepository
                .findById(departmentId)
                .filter(item -> Boolean.TRUE.equals(item.getActive()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Active department not found"));

        return mapToResponse(department);
    }

    @Transactional
    public DepartmentResponse updateDepartment(
            Long departmentId,
            DepartmentRequest request) {

        Department department = departmentRepository
                .findById(departmentId)
                .filter(item -> Boolean.TRUE.equals(item.getActive()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Active department not found"));

        departmentRepository.findByName(request.getName())
                .filter(existing -> !existing.getId().equals(departmentId))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "Department name already exists");
                });

        department.setName(request.getName());
        department.setDescription(request.getDescription());

        Department updatedDepartment =
                departmentRepository.save(department);

        return mapToResponse(updatedDepartment);
    }

    @Transactional
    public void deactivateDepartment(Long departmentId) {

        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Department not found"));

        department.setActive(false);

        departmentRepository.save(department);
    }

    private DepartmentResponse mapToResponse(Department department) {

        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription(),
                department.getActive(),
                department.getCreatedAt()
        );
    }
}
