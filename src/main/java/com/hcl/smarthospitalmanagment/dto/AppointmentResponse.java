package com.hcl.smarthospitalmanagment.dto;

import lombok.Data;
import java.time.*;
import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;

@Data
public class AppointmentResponse {
    private Long id;
    private Long tokenNumber;
    private Long patientId;
    private Long doctorId;
    private String patientName;
    private String doctorName;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private boolean emergency;
    private AppointmentStatus status;
}
