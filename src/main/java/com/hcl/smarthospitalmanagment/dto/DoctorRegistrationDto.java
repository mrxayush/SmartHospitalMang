package com.hcl.smarthospitalmanagment.dto;

import lombok.Data;
import java.time.*;
import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;

@Data
public class DoctorRegistrationDto {
    private String doctorName;
    private String doctorSpecialization;
    private String phoneNo;
    private double fees;
}
