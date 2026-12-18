package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.dto.*;
import java.util.List;
import com.hcl.smarthospitalmanagment.entity.*;
import com.hcl.smarthospitalmanagment.repository.*;
import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;

@Service
public class AppointmentServiceImpl implements AppointmentService {
    private AppointmentRepository appointmentRepository;
    private PatientRepository patientRepository;
    private DoctorRepository doctorRepository;
    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, PatientRepository patientRepository, DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }
    @Override
    public AppointmentResponse bookAppointment(AppointmentBookingDto dto) {
        Patient patient = patientRepository.findById(dto.getPatientId()).orElseThrow(() -> new RuntimeException("Patient not found"));
        Doctor doctor = doctorRepository.findById(dto.getDoctorId()).orElseThrow(() -> new RuntimeException("Doctor not found"));
        if (!doctor.isAvailable()) {
            throw new RuntimeException("Doctor not available");
        }
        if (dto.getAppointmentDate() == null || dto.getAppointmentTime() == null) {
            throw new RuntimeException("Date and time required");
        }
        if (appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTime(doctor.getId(), dto.getAppointmentDate(), dto.getAppointmentTime())) {
            throw new RuntimeException("Slot already booked");
        }
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(dto.getAppointmentDate());
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setEmergency(dto.isEmergency());
        Appointment saved = appointmentRepository.save(appointment);
        return convertToResponse(saved);
    }
    @Override
    public AppointmentResponse getAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> new RuntimeException("Appointment not found"));
        return convertToResponse(appointment);
    }
    @Override
    public AppointmentResponse updateStatus(Long id, AppointmentStatusDto dto) {
        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> new RuntimeException("Appointment not found"));
        if (dto.getStatus() == null) throw new RuntimeException("Status required");
        appointment.setStatus(dto.getStatus());
        return convertToResponse(appointmentRepository.save(appointment));
    }
    @Override
    public List<AppointmentResponse> getQueue(LocalDate date) {
        List<AppointmentStatus> statuses = Arrays.asList(AppointmentStatus.BOOKED, AppointmentStatus.WAITING);
        return toResponses(appointmentRepository.findByAppointmentDateAndStatusInOrderByEmergencyDescAppointmentTimeAscIdAsc(date, statuses));
    }

    @Override
    public List<AppointmentResponse> getAllAppointments() {
        return toResponses(appointmentRepository.findAllByOrderByAppointmentDateDescAppointmentTimeAscIdDesc());
    }

    @Override
    public List<AppointmentResponse> getAppointmentsForDoctor(Long doctorId) {
        return toResponses(appointmentRepository.findByDoctorIdOrderByAppointmentDateAscAppointmentTimeAscIdAsc(doctorId));
    }

    @Override
    public List<AppointmentResponse> getAppointmentsForPatient(Long patientId) {
        return toResponses(appointmentRepository.findByPatientIdOrderByAppointmentDateDescAppointmentTimeDescIdDesc(patientId));
    }

    private List<AppointmentResponse> toResponses(List<Appointment> appointments) {
        List<AppointmentResponse> responses = new ArrayList<>();
        for (Appointment appointment : appointments) {
            responses.add(convertToResponse(appointment));
        }
        return responses;
    }
    private AppointmentResponse convertToResponse(Appointment saved) {
        AppointmentResponse response = new AppointmentResponse();
        response.setId(saved.getId());
        response.setTokenNumber(saved.getId());
        response.setPatientId(saved.getPatient().getId());
        response.setDoctorId(saved.getDoctor().getId());
        response.setPatientName(saved.getPatient().getPatientName());
        response.setDoctorName(saved.getDoctor().getDoctorName());
        response.setAppointmentDate(saved.getAppointmentDate());
        response.setAppointmentTime(saved.getAppointmentTime());
        response.setEmergency(saved.isEmergency());
        response.setStatus(saved.getStatus());
        return response;
    }
}
