package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.dto.*;
import java.util.List;
import java.time.LocalDate;
public interface AppointmentService {
    AppointmentResponse bookAppointment(AppointmentBookingDto dto);
    AppointmentResponse getAppointment(Long id);
    AppointmentResponse updateStatus(Long id, AppointmentStatusDto dto);
    List<AppointmentResponse> getQueue(LocalDate date);
}
