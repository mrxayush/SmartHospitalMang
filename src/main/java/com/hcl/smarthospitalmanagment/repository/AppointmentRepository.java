package com.hcl.smarthospitalmanagment.repository;

import com.hcl.smarthospitalmanagment.entity.Appointment;
import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment,Long> {
    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTime(Long doctorId, LocalDate date, LocalTime time);
    List<Appointment> findByAppointmentDateAndStatusInOrderByEmergencyDescAppointmentTimeAscIdAsc(LocalDate date, List<AppointmentStatus> statuses);
    List<Appointment> findAllByOrderByAppointmentDateDescAppointmentTimeAscIdDesc();
    List<Appointment> findByDoctorIdOrderByAppointmentDateAscAppointmentTimeAscIdAsc(Long doctorId);
    List<Appointment> findByPatientIdOrderByAppointmentDateDescAppointmentTimeDescIdDesc(Long patientId);
}
