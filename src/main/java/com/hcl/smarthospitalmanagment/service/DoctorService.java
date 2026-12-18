package com.hcl.smarthospitalmanagment.service;

import com.hcl.smarthospitalmanagment.dto.*;
import java.util.List;

public interface DoctorService {
    DoctorResponse regService(DoctorRegistrationDto dto);
    List<DoctorResponse> getAvailableDoctors();
    List<DoctorResponse> getAllDoctors();
    DoctorResponse updateAvailability(Long id, AvailabilityDto dto);
    DoctorResponse getByUsername(String username);
    DoctorResponse updateAvailabilityByUsername(String username, boolean available);
}
