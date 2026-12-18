package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.Enum.Role;
import com.hcl.smarthospitalmanagment.dto.UserRegistrationDto;
import com.hcl.smarthospitalmanagment.dto.UserResponse;
import com.hcl.smarthospitalmanagment.entity.Patient;
import com.hcl.smarthospitalmanagment.entity.User;
import com.hcl.smarthospitalmanagment.repository.PatientRepository;
import com.hcl.smarthospitalmanagment.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository,
                           PatientRepository patientRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse registerUser(UserRegistrationDto dto) {
        String username = dto.getUsername() != null ? dto.getUsername().trim() : "";
        String fullName = dto.getFullName() != null ? dto.getFullName().trim() : "";
        String email = dto.getEmail() != null ? dto.getEmail().trim().toLowerCase() : "";
        String phoneNo = dto.getPhoneNo() != null ? dto.getPhoneNo().trim() : "";
        String password = dto.getPassword() != null ? dto.getPassword() : "";

        if (username.isEmpty() || fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            throw new RuntimeException("All required registration fields must be filled.");
        }
        if (password.length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters long.");
        }
        if (dto.getConfirmPassword() != null && !password.equals(dto.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username is already taken.");
        }
        if (userRepository.existsByEmail(email) || patientRepository.existsByEmail(email)) {
            throw new RuntimeException("Email is already registered.");
        }
        if (!phoneNo.isEmpty() && patientRepository.existsByPhone(phoneNo)) {
            throw new RuntimeException("Phone number is already registered.");
        }

        // Only patients can self-register
        User user = new User();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.PATIENT);
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        Patient patient = new Patient();
        patient.setPatientName(fullName);
        patient.setEmail(email);
        patient.setPhone(phoneNo);
        patient.setGender(dto.getGender());
        patient.setPatientAge(dto.getPatientAge());
        patient.setAddress(dto.getAddress());
        patient.setUser(savedUser);
        patientRepository.save(patient);

        return toResponse(savedUser);
    }

    private UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        return response;
    }
}
