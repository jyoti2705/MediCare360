
package com.medicare360.laboratory.repository;

import com.medicare360.laboratory.entity.LabTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LabTestRepository extends JpaRepository<LabTest, Long> {

    List<LabTest> findByPatientUserEmail(String email);

    List<LabTest> findByDoctorUserEmail(String email);
}
