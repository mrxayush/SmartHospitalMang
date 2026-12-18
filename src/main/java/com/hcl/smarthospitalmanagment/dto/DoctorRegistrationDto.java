package com.hcl.smarthospitalmanagment.dto;

import lombok.Data;

@Data
public class DoctorRegistrationDto {
    private String doctorName;
    private String doctorSpecialization;
    private String phoneNo;
    private double fees;
    private String username;
    private String email;
    private String password;
}
