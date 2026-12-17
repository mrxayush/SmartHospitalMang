package com.hcl.smarthospitalmanagment.dto;

import lombok.Data;

@Data
public class PatientRegistrationDto {

    private String patientName;
    private String gender;
    private int patientAge;
    private String address;
    private String phoneNo;
    private String email;
}
