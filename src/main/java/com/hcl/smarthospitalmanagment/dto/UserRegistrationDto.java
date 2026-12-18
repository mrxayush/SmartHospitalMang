package com.hcl.smarthospitalmanagment.dto;

import lombok.Data;

@Data
public class UserRegistrationDto {
    private String username;
    private String fullName;
    private String email;
    private String phoneNo;
    private String gender;
    private int patientAge;
    private String address;
    private String password;
    private String confirmPassword;
}
