package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.Enum.Role;
import com.hcl.smarthospitalmanagment.dto.*;
import com.hcl.smarthospitalmanagment.entity.Doctor;
import com.hcl.smarthospitalmanagment.entity.User;
import com.hcl.smarthospitalmanagment.repository.DoctorRepository;
import com.hcl.smarthospitalmanagment.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorServiceImpl(DoctorRepository doctorRepository,
                             UserRepository userRepository,
                             PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public DoctorResponse regService(DoctorRegistrationDto dto) {
        Doctor doctor = new Doctor();
        doctor.setDoctorName(dto.getDoctorName());
        doctor.setDoctorSpecialization(dto.getDoctorSpecialization());
        doctor.setPhoneNo(dto.getPhoneNo());
        doctor.setFees(dto.getFees());

        String username = dto.getUsername() != null ? dto.getUsername().trim() : "";
        String password = dto.getPassword() != null ? dto.getPassword() : "";
        if (!username.isEmpty()) {
            if (password.length() < 6) {
                throw new RuntimeException("Doctor password must be at least 6 characters.");
            }
            if (userRepository.existsByUsername(username)) {
                throw new RuntimeException("Doctor username is already taken.");
            }
            String email = (dto.getEmail() != null && !dto.getEmail().trim().isEmpty())
                    ? dto.getEmail().trim().toLowerCase()
                    : username + "@smarthospital.local";
            if (userRepository.existsByEmail(email)) {
                throw new RuntimeException("Email is already registered.");
            }

            User user = new User();
            user.setUsername(username);
            user.setFullName(dto.getDoctorName());
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(Role.DOCTOR);
            user.setEnabled(true);
            doctor.setUser(userRepository.save(user));
        }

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
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        doctor.setAvailable(dto.isAvailable());
        return convertToResponse(doctorRepository.save(doctor));
    }

    @Override
    public DoctorResponse getByUsername(String username) {
        Doctor doctor = doctorRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Doctor profile not found for user: " + username));
        return convertToResponse(doctor);
    }

    @Override
    public DoctorResponse updateAvailabilityByUsername(String username, boolean available) {
        Doctor doctor = doctorRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Doctor profile not found for user: " + username));
        doctor.setAvailable(available);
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
        if (saved.getUser() != null) {
            response.setUsername(saved.getUser().getUsername());
        }
        return response;
    }
}
