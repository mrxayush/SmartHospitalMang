package com.hcl.smarthospitalmanagment.dto;

import lombok.Data;
import java.time.*;
import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;

@Data
public class AvailabilityDto {
    private boolean available;
}
