package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.dto.*;
import java.util.List;
import com.hcl.smarthospitalmanagment.entity.Doctor;
import com.hcl.smarthospitalmanagment.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;

@Service
public class DoctorServiceImpl implements DoctorService {
    private DoctorRepository doctorRepository;
    public DoctorServiceImpl(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }
    @Override
    public DoctorResponse regService(DoctorRegistrationDto dto) {
        Doctor doctor = new Doctor();
        doctor.setDoctorName(dto.getDoctorName());
        doctor.setDoctorSpecialization(dto.getDoctorSpecialization());
        doctor.setPhoneNo(dto.getPhoneNo());
        doctor.setFees(dto.getFees());
        Doctor saved = doctorRepository.save(doctor);
        return convertToResponse(saved);
    }
    @Override
    public List<DoctorResponse> getAvailableDoctors() {
        List<DoctorResponse> responses = new ArrayList<>();
        for (Doctor doctor : doctorRepository.findByAvailableTrue()) {
            responses.add(convertToResponse(doctor));
        }
        return responses;
    }
    @Override
    public List<DoctorResponse> getAllDoctors() {
        List<DoctorResponse> responses = new ArrayList<>();
        for (Doctor doctor : doctorRepository.findAll()) {
            responses.add(convertToResponse(doctor));
        }
        return responses;
    }
    @Override
    public DoctorResponse updateAvailability(Long id, AvailabilityDto dto) {
        Doctor doctor = doctorRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
        doctor.setAvailable(dto.isAvailable());
        return convertToResponse(doctorRepository.save(doctor));
    }
    private DoctorResponse convertToResponse(Doctor saved) {
        DoctorResponse response = new DoctorResponse();
        response.setId(saved.getId());
        response.setDoctorName(saved.getDoctorName());
        response.setDoctorSpecialization(saved.getDoctorSpecialization());
        response.setPhoneNo(saved.getPhoneNo());
        response.setFees(saved.getFees());
        response.setAvailable(saved.isAvailable());
        return response;
    }
}
