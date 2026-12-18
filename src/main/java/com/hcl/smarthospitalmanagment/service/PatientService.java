package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.dto.PatientRegistrationDto;
import com.hcl.smarthospitalmanagment.dto.PatientResponse;
import java.util.List;

public interface PatientService {
    public PatientResponse regService(PatientRegistrationDto patientRegistrationDto);
    List<PatientResponse> getAllPatients();
    PatientResponse getByUsername(String username);
}
