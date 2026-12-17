package com.hcl.smarthospitalmanagment.controller;

import com.hcl.smarthospitalmanagment.dto.*;
import java.util.List;
import com.hcl.smarthospitalmanagment.service.AppointmentServiceImpl;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private AppointmentServiceImpl service;
    public AppointmentController(AppointmentServiceImpl service) {
        this.service = service;
    }
    @PostMapping
    public AppointmentResponse bookAppointment(@RequestBody AppointmentBookingDto dto) { return service.bookAppointment(dto); }
    @GetMapping("/{id}")
    public AppointmentResponse getAppointment(@PathVariable Long id) { return service.getAppointment(id); }
    @PutMapping("/{id}/status")
    public AppointmentResponse updateStatus(@PathVariable Long id, @RequestBody AppointmentStatusDto dto) { return service.updateStatus(id, dto); }
    @GetMapping("/queue")
    public List<AppointmentResponse> getQueue(@RequestParam(required=false) @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate date) {
        if (date == null) date = java.time.LocalDate.now();
        return service.getQueue(date);
    }
}
