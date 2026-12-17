package com.hcl.smarthospitalmanagment.dto;

import lombok.Data;

@Data
public class PatientResponse {

    private Long id;
    private String patientName;
    private String gender;
    private int patientAge;
    private String address;
    private String phoneNo;
    private String email;
}
