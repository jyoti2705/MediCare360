
package com.medicare360.appointment.repository;
import java.util.List;

import com.medicare360.appointment.entity.Appointment;
import com.medicare360.appointment.enums.AppointmentStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    boolean existsByDoctorIdAndAppointmentDateTimeAndStatusNot(
            Long doctorId,
            LocalDateTime appointmentDateTime,
            AppointmentStatus status
    );
    List<Appointment> findByPatientUserEmail(String email);
    List<Appointment> findByDoctorUserEmail(String email);
    boolean existsByDoctorIdAndPatientIdAndStatusIn(
            Long doctorId,
            Long patientId,
            List<AppointmentStatus> statuses
    );
}
