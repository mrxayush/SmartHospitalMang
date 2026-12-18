package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.dto.UserRegistrationDto;
import com.hcl.smarthospitalmanagment.dto.UserResponse;

public interface AuthService {
    UserResponse registerUser(UserRegistrationDto dto);
}
