package com.hcl.smarthospitalmanagment.controller;

import com.hcl.smarthospitalmanagment.dto.*;
import java.util.List;
import com.hcl.smarthospitalmanagment.service.DoctorServiceImpl;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private DoctorServiceImpl service;
    public DoctorController(DoctorServiceImpl service) {
        this.service = service;
    }
    @PostMapping
    public DoctorResponse doctorRegistration(@RequestBody DoctorRegistrationDto dto) { return service.regService(dto); }
    @GetMapping
    public List<DoctorResponse> getDoctors() { return service.getAvailableDoctors(); }
    @PutMapping("/{id}/availability")
    public DoctorResponse updateAvailability(@PathVariable Long id, @RequestBody AvailabilityDto dto) { return service.updateAvailability(id, dto); }
}
