package com.hcl.smarthospitalmanagment.controller;

import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;
import com.hcl.smarthospitalmanagment.dto.*;
import com.hcl.smarthospitalmanagment.service.AppointmentService;
import com.hcl.smarthospitalmanagment.service.DoctorService;
import com.hcl.smarthospitalmanagment.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WebController.class)
class WebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private AppointmentService appointmentService;

    @Test
    void queuePageRenders() throws Exception {
        AppointmentResponse item = new AppointmentResponse();
        item.setId(1L);
        item.setTokenNumber(1L);
        item.setPatientName("Rahul");
        item.setDoctorName("Dr Sharma");
        item.setAppointmentDate(LocalDate.of(2026, 12, 18));
        item.setAppointmentTime(LocalTime.of(10, 0));
        item.setEmergency(true);
        item.setStatus(AppointmentStatus.BOOKED);

        when(appointmentService.getQueue(any())).thenReturn(List.of(item));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Appointment Queue")))
                .andExpect(content().string(containsString("Rahul")))
                .andExpect(content().string(containsString("EMERGENCY")));
    }

    @Test
    void patientsPageAndRegisterFlow() throws Exception {
        when(patientService.getAllPatients()).thenReturn(List.of());
        PatientResponse saved = new PatientResponse();
        saved.setId(10L);
        saved.setPatientName("Rahul");
        when(patientService.regService(any())).thenReturn(saved);

        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Register Patient")));

        mockMvc.perform(post("/patients")
                        .param("patientName", "Rahul")
                        .param("gender", "Male")
                        .param("patientAge", "22")
                        .param("phoneNo", "9876543210")
                        .param("email", "rahul@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patients"))
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    void doctorsPageAndToggleFlow() throws Exception {
        DoctorResponse doc = new DoctorResponse();
        doc.setId(1L);
        doc.setDoctorName("Dr Sharma");
        doc.setDoctorSpecialization("Cardiology");
        doc.setPhoneNo("9876543211");
        doc.setFees(500);
        doc.setAvailable(true);

        when(doctorService.getAllDoctors()).thenReturn(List.of(doc));
        when(doctorService.updateAvailability(any(), any())).thenReturn(doc);

        mockMvc.perform(get("/doctors"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Dr Sharma")));

        mockMvc.perform(post("/doctors/1/availability").param("available", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/doctors"));
    }

    @Test
    void appointmentsPageBookAndLookup() throws Exception {
        when(patientService.getAllPatients()).thenReturn(List.of());
        when(doctorService.getAvailableDoctors()).thenReturn(List.of());

        AppointmentResponse resp = new AppointmentResponse();
        resp.setId(5L);
        resp.setTokenNumber(5L);
        resp.setPatientName("Rahul");
        resp.setDoctorName("Dr Sharma");
        resp.setAppointmentDate(LocalDate.of(2026, 12, 18));
        resp.setAppointmentTime(LocalTime.of(10, 0));
        resp.setStatus(AppointmentStatus.BOOKED);

        when(appointmentService.getAppointment(5L)).thenReturn(resp);
        when(appointmentService.bookAppointment(any())).thenReturn(resp);

        mockMvc.perform(get("/appointments").param("lookupId", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("#5")))
                .andExpect(content().string(containsString("Dr Sharma")));

        mockMvc.perform(post("/appointments")
                        .param("patientId", "1")
                        .param("doctorId", "1")
                        .param("appointmentDate", "2026-12-18")
                        .param("appointmentTime", "10:00")
                        .param("emergency", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appointments?lookupId=5"));
    }
}
