package com.hcl.smarthospitalmanagment.dto;

import com.hcl.smarthospitalmanagment.Enum.Role;
import lombok.Data;

@Data
public class UserResponse {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private Role role;
}
