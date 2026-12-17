package com.hcl.smarthospitalmanagment.controller;

import com.hcl.smarthospitalmanagment.Enum.AppointmentStatus;
import com.hcl.smarthospitalmanagment.dto.*;
import com.hcl.smarthospitalmanagment.service.AppointmentService;
import com.hcl.smarthospitalmanagment.service.DoctorService;
import com.hcl.smarthospitalmanagment.service.PatientService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * Server-rendered Thymeleaf MVC controller for Smart Hospital Management.
 */
@Controller
public class WebController {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public WebController(PatientService patientService,
                         DoctorService doctorService,
                         AppointmentService appointmentService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/")
    public String queueDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {
        LocalDate selectedDate = (date != null) ? date : LocalDate.now();
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("queue", appointmentService.getQueue(selectedDate));
        model.addAttribute("statuses", AppointmentStatus.values());
        return "index";
    }

    @GetMapping("/patients")
    public String patientsPage(Model model) {
        if (!model.containsAttribute("patientForm")) {
            model.addAttribute("patientForm", new PatientRegistrationDto());
        }
        model.addAttribute("patients", patientService.getAllPatients());
        return "patients";
    }

    @PostMapping("/patients")
    public String registerPatient(@ModelAttribute("patientForm") PatientRegistrationDto dto,
                                  RedirectAttributes redirectAttributes) {
        try {
            PatientResponse saved = patientService.regService(dto);
            redirectAttributes.addFlashAttribute("success",
                    "Patient registered! ID: " + saved.getId() + " (" + saved.getPatientName() + ")");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("patientForm", dto);
        }
        return "redirect:/patients";
    }

    @GetMapping("/doctors")
    public String doctorsPage(Model model) {
        if (!model.containsAttribute("doctorForm")) {
            model.addAttribute("doctorForm", new DoctorRegistrationDto());
        }
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "doctors";
    }

    @PostMapping("/doctors")
    public String registerDoctor(@ModelAttribute("doctorForm") DoctorRegistrationDto dto,
                                 RedirectAttributes redirectAttributes) {
        try {
            DoctorResponse saved = doctorService.regService(dto);
            redirectAttributes.addFlashAttribute("success",
                    "Doctor registered! ID: " + saved.getId() + " (" + saved.getDoctorName() + ")");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("doctorForm", dto);
        }
        return "redirect:/doctors";
    }

    @PostMapping("/doctors/{id}/availability")
    public String toggleDoctorAvailability(@PathVariable Long id,
                                           @RequestParam boolean available,
                                           RedirectAttributes redirectAttributes) {
        try {
            AvailabilityDto dto = new AvailabilityDto();
            dto.setAvailable(available);
            DoctorResponse updated = doctorService.updateAvailability(id, dto);
            redirectAttributes.addFlashAttribute("success",
                    updated.getDoctorName() + " marked as " + (updated.isAvailable() ? "Available" : "Unavailable"));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/doctors";
    }

    @GetMapping("/appointments")
    public String appointmentsPage(@RequestParam(required = false) Long lookupId, Model model) {
        if (!model.containsAttribute("bookingForm")) {
            AppointmentBookingDto form = new AppointmentBookingDto();
            form.setAppointmentDate(LocalDate.now());
            model.addAttribute("bookingForm", form);
        }
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAvailableDoctors());
        model.addAttribute("statuses", AppointmentStatus.values());
        model.addAttribute("lookupId", lookupId);

        if (lookupId != null) {
            try {
                model.addAttribute("appointment", appointmentService.getAppointment(lookupId));
            } catch (RuntimeException ex) {
                model.addAttribute("lookupError", ex.getMessage());
            }
        }
        return "appointments";
    }

    @PostMapping("/appointments")
    public String bookAppointment(@ModelAttribute("bookingForm") AppointmentBookingDto dto,
                                  RedirectAttributes redirectAttributes) {
        try {
            AppointmentResponse booked = appointmentService.bookAppointment(dto);
            redirectAttributes.addFlashAttribute("success",
                    "Appointment booked! Token #" + booked.getTokenNumber());
            return "redirect:/appointments?lookupId=" + booked.getId();
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("bookingForm", dto);
            return "redirect:/appointments";
        }
    }

    @PostMapping("/appointments/{id}/status")
    public String updateAppointmentStatus(@PathVariable Long id,
                                          @RequestParam AppointmentStatus status,
                                          @RequestParam(defaultValue = "/") String redirectTo,
                                          RedirectAttributes redirectAttributes) {
        try {
            AppointmentStatusDto dto = new AppointmentStatusDto();
            dto.setStatus(status);
            AppointmentResponse updated = appointmentService.updateStatus(id, dto);
            redirectAttributes.addFlashAttribute("success",
                    "Token #" + updated.getTokenNumber() + " updated to " + updated.getStatus());
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        String safeRedirect = (redirectTo != null && redirectTo.startsWith("/") && !redirectTo.startsWith("//"))
                ? redirectTo : "/";
        return "redirect:" + safeRedirect;
    }
}
