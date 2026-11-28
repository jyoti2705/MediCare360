
package com.medicare360.department.service;

import com.medicare360.department.dto.DepartmentRequest;
import com.medicare360.department.dto.DepartmentResponse;
import com.medicare360.department.entity.Department;
import com.medicare360.department.repository.DepartmentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void createDepartmentSuccessfully() {

        DepartmentRequest request = new DepartmentRequest();
        request.setName("Neurology");
        request.setDescription("Brain and nerve care");

        Department savedDepartment = new Department();
        savedDepartment.setId(1L);
        savedDepartment.setName("Neurology");
        savedDepartment.setDescription("Brain and nerve care");
        savedDepartment.setActive(true);

        when(departmentRepository.existsByName("Neurology"))
                .thenReturn(false);

        when(departmentRepository.save(any(Department.class)))
                .thenReturn(savedDepartment);

        DepartmentResponse response =
                departmentService.createDepartment(request);

        assertNotNull(response);
        assertEquals("Neurology", response.getName());
        assertEquals("Brain and nerve care", response.getDescription());
        assertTrue(response.getActive());

        verify(departmentRepository).save(any(Department.class));
    }

    @Test
    void createDepartmentShouldRejectDuplicateName() {

        DepartmentRequest request = new DepartmentRequest();
        request.setName("Cardiology");
        request.setDescription("Heart care");

        when(departmentRepository.existsByName("Cardiology"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.createDepartment(request)
        );

        assertEquals("Department already exists", exception.getMessage());

        verify(departmentRepository, never()).save(any(Department.class));
    }

    @Test
    void getAllDepartmentsShouldReturnActiveDepartments() {

        Department activeDepartment = new Department();
        activeDepartment.setId(1L);
        activeDepartment.setName("Cardiology");
        activeDepartment.setDescription("Heart care");
        activeDepartment.setActive(true);

        Department inactiveDepartment = new Department();
        inactiveDepartment.setId(2L);
        inactiveDepartment.setName("Neurology");
        inactiveDepartment.setActive(false);

        when(departmentRepository.findAll())
                .thenReturn(java.util.List.of(
                        activeDepartment,
                        inactiveDepartment
                ));

        java.util.List<DepartmentResponse> result =
                departmentService.getAllDepartments();

        assertEquals(1, result.size());
        assertEquals("Cardiology", result.get(0).getName());
        assertTrue(result.get(0).getActive());
    }

    @Test
    void getDepartmentByIdSuccessfully() {

        Department department = new Department();
        department.setId(1L);
        department.setName("Cardiology");
        department.setDescription("Heart care");
        department.setActive(true);

        when(departmentRepository.findById(1L))
                .thenReturn(java.util.Optional.of(department));

        DepartmentResponse response =
                departmentService.getDepartmentById(1L);

        assertNotNull(response);
        assertEquals("Cardiology", response.getName());
        assertTrue(response.getActive());
    }

    @Test
    void getDepartmentByIdShouldThrowExceptionWhenNotFound() {

        when(departmentRepository.findById(99L))
                .thenReturn(java.util.Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.getDepartmentById(99L)
        );

        assertEquals("Active department not found", exception.getMessage());
    }
    @Test
    void updateDepartmentSuccessfully() {

        Department department = new Department();
        department.setId(1L);
        department.setName("Cardiology");
        department.setDescription("Heart care");
        department.setActive(true);

        DepartmentRequest request = new DepartmentRequest();
        request.setName("Neurology");
        request.setDescription("Brain and nerve care");

        when(departmentRepository.findById(1L))
                .thenReturn(java.util.Optional.of(department));

        when(departmentRepository.findByName("Neurology"))
                .thenReturn(java.util.Optional.empty());

        when(departmentRepository.save(any(Department.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DepartmentResponse response =
                departmentService.updateDepartment(1L, request);

        assertEquals("Neurology", response.getName());
        assertEquals("Brain and nerve care", response.getDescription());
    }

    @Test
    void deactivateDepartmentSuccessfully() {

        Department department = new Department();
        department.setId(1L);
        department.setName("Cardiology");
        department.setActive(true);

        when(departmentRepository.findById(1L))
                .thenReturn(java.util.Optional.of(department));

        when(departmentRepository.save(any(Department.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        departmentService.deactivateDepartment(1L);

        assertFalse(department.getActive());

        verify(departmentRepository).save(department);
    }
}
