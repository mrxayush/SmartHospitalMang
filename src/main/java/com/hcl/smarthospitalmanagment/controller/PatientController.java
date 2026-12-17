package com.hcl.smarthospitalmanagment.controller;


import com.hcl.smarthospitalmanagment.dto.PatientRegistrationDto;
import com.hcl.smarthospitalmanagment.dto.PatientResponse;
import com.hcl.smarthospitalmanagment.service.PatientServiceImpl;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/patients", "/patient"})
public class PatientController {

    private PatientServiceImpl patientService;

    public PatientController(PatientServiceImpl patientService) {
        this.patientService = patientService;
    }

    @PostMapping({"", "/reg"})
    public PatientResponse patientRegistration(@RequestBody PatientRegistrationDto patientRegistrationDto)
        {
            return patientService.regService(patientRegistrationDto);
        }
}
