package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.Enum.Role;
import com.hcl.smarthospitalmanagment.dto.UserRegistrationDto;
import com.hcl.smarthospitalmanagment.dto.UserResponse;
import com.hcl.smarthospitalmanagment.entity.Patient;
import com.hcl.smarthospitalmanagment.entity.User;
import com.hcl.smarthospitalmanagment.repository.PatientRepository;
import com.hcl.smarthospitalmanagment.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PatientRepository patientRepository;

    private PasswordEncoder passwordEncoder;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthServiceImpl(userRepository, patientRepository, passwordEncoder);
    }

    @Test
    void registerUserCreatesPatientRoleAndLinkedPatientRecord() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setFullName("Rahul Verma");
        dto.setUsername("rahul");
        dto.setEmail("RAHUL@example.com");
        dto.setPhoneNo("9876543210");
        dto.setGender("Male");
        dto.setPatientAge(22);
        dto.setPassword("pass1234");
        dto.setConfirmPassword("pass1234");

        when(userRepository.existsByUsername("rahul")).thenReturn(false);
        when(userRepository.existsByEmail("rahul@example.com")).thenReturn(false);
        when(patientRepository.existsByEmail("rahul@example.com")).thenReturn(false);
        when(patientRepository.existsByPhone("9876543210")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });

        UserResponse response = authService.registerUser(dto);

        assertEquals(7L, response.getId());
        assertEquals("rahul", response.getUsername());
        assertEquals("rahul@example.com", response.getEmail());
        assertEquals(Role.PATIENT, response.getRole());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertTrue(passwordEncoder.matches("pass1234", userCaptor.getValue().getPassword()));

        ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(patientCaptor.capture());
        assertEquals("Rahul Verma", patientCaptor.getValue().getPatientName());
        assertEquals("9876543210", patientCaptor.getValue().getPhone());
        assertEquals(7L, patientCaptor.getValue().getUser().getId());
    }

    @Test
    void registerUserRejectsMismatchedPasswords() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setFullName("Rahul");
        dto.setUsername("rahul");
        dto.setEmail("rahul@example.com");
        dto.setPassword("pass1234");
        dto.setConfirmPassword("different");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.registerUser(dto));
        assertEquals("Passwords do not match.", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUserRejectsDuplicateUsername() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setFullName("Rahul");
        dto.setUsername("rahul");
        dto.setEmail("rahul@example.com");
        dto.setPassword("pass1234");
        dto.setConfirmPassword("pass1234");

        when(userRepository.existsByUsername("rahul")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.registerUser(dto));
        assertEquals("Username is already taken.", ex.getMessage());
        verify(userRepository, never()).save(any());
    }
}
