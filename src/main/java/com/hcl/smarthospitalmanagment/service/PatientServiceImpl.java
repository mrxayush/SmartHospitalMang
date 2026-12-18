package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.dto.PatientRegistrationDto;
import com.hcl.smarthospitalmanagment.dto.PatientResponse;
import com.hcl.smarthospitalmanagment.entity.Patient;
import com.hcl.smarthospitalmanagment.repository.PatientRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class PatientServiceImpl implements PatientService{

    private PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public PatientResponse regService(PatientRegistrationDto patientRegistrationDto) {

            if(patientRepository.existsByEmail(patientRegistrationDto.getEmail()))
            {
                throw new RuntimeException("Patient Already Exists by this Email Id.");
            }

        if (patientRepository.existsByPhone(patientRegistrationDto.getPhoneNo())) {
            throw new RuntimeException("Phone already registered");
        }


        Patient patient = new Patient();
        patient.setPatientName(patientRegistrationDto.getPatientName());
        patient.setEmail(patientRegistrationDto.getEmail());
        patient.setAddress(patientRegistrationDto.getAddress());
        patient.setGender(patientRegistrationDto.getGender());
        patient.setPatientAge(patientRegistrationDto.getPatientAge());
        patient.setPhone(patientRegistrationDto.getPhoneNo());

        Patient saved = patientRepository.save(patient);

        return convertToResponse(saved);

    }

    @Override
    public List<PatientResponse> getAllPatients() {
        List<PatientResponse> responses = new ArrayList<>();
        for (Patient patient : patientRepository.findAll()) {
            responses.add(convertToResponse(patient));
        }
        return responses;
    }

    @Override
    public PatientResponse getByUsername(String username) {
        Patient patient = patientRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Patient profile not found for user: " + username));
        return convertToResponse(patient);
    }

    private PatientResponse convertToResponse(Patient saved) {
        PatientResponse patientResponse = new PatientResponse();
        patientResponse.setPatientName(saved.getPatientName());
        patientResponse.setAddress(saved.getAddress());
        patientResponse.setEmail(saved.getEmail());
        patientResponse.setGender(saved.getGender());
        patientResponse.setId(saved.getId());
        patientResponse.setPatientAge(saved.getPatientAge());
        patientResponse.setPhoneNo(saved.getPhone());
        return patientResponse;
    }
}
