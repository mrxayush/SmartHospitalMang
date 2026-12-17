package com.hcl.smarthospitalmanagment.dto;

import lombok.Data;
import java.time.*;
import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;

@Data
public class AppointmentBookingDto {
    private Long patientId;
    private Long doctorId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private boolean emergency;
}
