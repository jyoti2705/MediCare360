
package com.medicare360.prescription.repository;

import com.medicare360.prescription.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByPatientUserEmail(String email);

    List<Prescription> findByDoctorUserEmail(String email);
}
