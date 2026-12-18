package com.hcl.smarthospitalmanagment.controller;

import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;
import com.hcl.smarthospitalmanagment.config.SecurityConfig;
import com.hcl.smarthospitalmanagment.dto.*;
import com.hcl.smarthospitalmanagment.service.AppointmentService;
import com.hcl.smarthospitalmanagment.service.CustomUserDetailsService;
import com.hcl.smarthospitalmanagment.service.DoctorService;
import com.hcl.smarthospitalmanagment.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = WebController.class, excludeAutoConfiguration = UserDetailsServiceAutoConfiguration.class)
@Import(SecurityConfig.class)
class WebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private AppointmentService appointmentService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void unauthenticatedRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminQueuePatientsDoctorsAndStatusFlows() throws Exception {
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
        when(patientService.getAllPatients()).thenReturn(List.of());
        when(doctorService.getAllDoctors()).thenReturn(List.of());

        PatientResponse savedPatient = new PatientResponse();
        savedPatient.setId(10L);
        savedPatient.setPatientName("Rahul");
        when(patientService.regService(any())).thenReturn(savedPatient);

        DoctorResponse savedDoctor = new DoctorResponse();
        savedDoctor.setId(2L);
        savedDoctor.setDoctorName("Dr Sharma");
        when(doctorService.regService(any())).thenReturn(savedDoctor);

        item.setStatus(AppointmentStatus.COMPLETED);
        when(appointmentService.updateStatus(any(), any())).thenReturn(item);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Appointment Queue")))
                .andExpect(content().string(containsString("Rahul")))
                .andExpect(content().string(containsString("EMERGENCY")));

        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Register Patient")));

        mockMvc.perform(post("/patients")
                        .with(csrf())
                        .param("patientName", "Rahul")
                        .param("gender", "Male")
                        .param("patientAge", "22")
                        .param("phoneNo", "9876543210")
                        .param("email", "rahul@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patients"))
                .andExpect(flash().attributeExists("success"));

        mockMvc.perform(get("/doctors"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Register New Doctor")));

        mockMvc.perform(post("/doctors")
                        .with(csrf())
                        .param("doctorName", "Dr Sharma")
                        .param("doctorSpecialization", "Cardiology")
                        .param("phoneNo", "9876543211")
                        .param("fees", "500")
                        .param("username", "drsharma")
                        .param("password", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/doctors"))
                .andExpect(flash().attributeExists("success"));

        mockMvc.perform(post("/appointments/1/status")
                        .with(csrf())
                        .param("status", "COMPLETED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    @WithMockUser(username = "rahul", roles = "PATIENT")
    void patientCanViewAvailableDoctorsBookAndSeeOwnAppointments() throws Exception {
        PatientResponse patient = new PatientResponse();
        patient.setId(5L);
        patient.setPatientName("Rahul");
        when(patientService.getByUsername("rahul")).thenReturn(patient);

        DoctorResponse doc = new DoctorResponse();
        doc.setId(1L);
        doc.setDoctorName("Dr Sharma");
        doc.setDoctorSpecialization("Cardiology");
        doc.setAvailable(true);
        when(doctorService.getAvailableDoctors()).thenReturn(List.of(doc));

        AppointmentResponse resp = new AppointmentResponse();
        resp.setId(5L);
        resp.setTokenNumber(5L);
        resp.setPatientId(5L);
        resp.setPatientName("Rahul");
        resp.setDoctorName("Dr Sharma");
        resp.setAppointmentDate(LocalDate.of(2026, 12, 18));
        resp.setAppointmentTime(LocalTime.of(10, 0));
        resp.setStatus(AppointmentStatus.BOOKED);

        when(appointmentService.getAppointmentsForPatient(5L)).thenReturn(List.of(resp));
        when(appointmentService.getAppointment(5L)).thenReturn(resp);
        when(appointmentService.bookAppointment(any())).thenReturn(resp);

        mockMvc.perform(get("/doctors"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Available Doctors")))
                .andExpect(content().string(containsString("Dr Sharma")))
                .andExpect(content().string(not(containsString("Register New Doctor"))));

        mockMvc.perform(get("/appointments").param("lookupId", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("My Appointments")))
                .andExpect(content().string(containsString("#5")));

        mockMvc.perform(post("/appointments")
                        .with(csrf())
                        .param("doctorId", "1")
                        .param("appointmentDate", "2026-12-18")
                        .param("appointmentTime", "10:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appointments?lookupId=5"));

        // Patient is forbidden from Admin/Doctor routes
        mockMvc.perform(get("/")).andExpect(status().isForbidden());
        mockMvc.perform(get("/patients")).andExpect(status().isForbidden());
        mockMvc.perform(get("/doctor")).andExpect(status().isForbidden());
        mockMvc.perform(post("/doctors").with(csrf()).param("doctorName", "X")).andExpect(status().isForbidden());
        mockMvc.perform(post("/appointments/5/status").with(csrf()).param("status", "COMPLETED")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "drsharma", roles = "DOCTOR")
    void doctorCanSeeOwnAppointmentsAndToggleOwnAvailability() throws Exception {
        DoctorResponse doctor = new DoctorResponse();
        doctor.setId(3L);
        doctor.setDoctorName("Dr Sharma");
        doctor.setDoctorSpecialization("Cardiology");
        doctor.setAvailable(true);

        AppointmentResponse appt = new AppointmentResponse();
        appt.setId(8L);
        appt.setTokenNumber(8L);
        appt.setPatientName("Rahul");
        appt.setDoctorName("Dr Sharma");
        appt.setAppointmentDate(LocalDate.of(2026, 12, 18));
        appt.setAppointmentTime(LocalTime.of(11, 0));
        appt.setStatus(AppointmentStatus.BOOKED);

        when(doctorService.getByUsername("drsharma")).thenReturn(doctor);
        when(appointmentService.getAppointmentsForDoctor(3L)).thenReturn(List.of(appt));

        DoctorResponse updated = new DoctorResponse();
        updated.setId(3L);
        updated.setAvailable(false);
        when(doctorService.updateAvailabilityByUsername("drsharma", false)).thenReturn(updated);

        mockMvc.perform(get("/doctor"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("My Appointments")))
                .andExpect(content().string(containsString("Rahul")))
                .andExpect(content().string(containsString("Mark Myself Unavailable")));

        mockMvc.perform(post("/doctor/availability")
                        .with(csrf())
                        .param("available", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/doctor"));
        verify(doctorService).updateAvailabilityByUsername("drsharma", false);

        // Doctor cannot access Admin or Patient-only actions
        mockMvc.perform(get("/")).andExpect(status().isForbidden());
        mockMvc.perform(get("/patients")).andExpect(status().isForbidden());
        mockMvc.perform(post("/doctors").with(csrf()).param("doctorName", "X")).andExpect(status().isForbidden());
        mockMvc.perform(post("/appointments/8/status").with(csrf()).param("status", "COMPLETED")).andExpect(status().isForbidden());
    }
}
