
package com.medicare360.billing.repository;

import com.medicare360.billing.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {

    List<Bill> findByPatientUserEmail(String email);
}
