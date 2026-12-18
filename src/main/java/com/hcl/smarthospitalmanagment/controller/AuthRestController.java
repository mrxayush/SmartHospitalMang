package com.hcl.smarthospitalmanagment.controller;

import com.hcl.smarthospitalmanagment.dto.UserRegistrationDto;
import com.hcl.smarthospitalmanagment.dto.UserResponse;
import com.hcl.smarthospitalmanagment.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthService authService;

    public AuthRestController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public UserResponse register(@RequestBody UserRegistrationDto dto) {
        return authService.registerUser(dto);
    }
}
