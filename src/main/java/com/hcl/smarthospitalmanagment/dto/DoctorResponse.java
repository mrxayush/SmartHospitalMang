package com.hcl.smarthospitalmanagment.dto;

import lombok.Data;
import java.time.*;
import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;

@Data
public class DoctorResponse {
    private Long id;
    private String doctorName;
    private String doctorSpecialization;
    private String phoneNo;
    private double fees;
    private boolean available;
    private String username;
}
