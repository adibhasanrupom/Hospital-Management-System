package com.hospital.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.model.Appointment;
import com.hospital.model.Patient;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;

import jakarta.servlet.http.HttpSession;

// Appointments: full CRUD for admin and booking/edit/cancel for the patient
@Controller
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    // lists used in the dropdowns
    private List<String> timeSlots = List.of("09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM",
            "04:00 PM", "05:00 PM", "06:00 PM");

    private List<String> statusList = List.of("Pending", "Confirmed", "Completed", "Cancelled");

    // ================= ADMIN PANEL =================

    // READ
    @GetMapping("/admin/appointments")
    public String adminList(Model model) {
        model.addAttribute("appointments", appointmentRepository.findAll());
        return "admin/appointments";
    }

    // CREATE (open empty form)
    @GetMapping("/admin/appointments/new")
    public String adminNewForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        addAdminFormLists(model);
        return "admin/appointment-form";
    }

    // CREATE and UPDATE
    @PostMapping("/admin/appointments/save")
    public String adminSave(@ModelAttribute Appointment appointment, @RequestParam Long patientId,
            @RequestParam Long doctorId, RedirectAttributes ra) {

        appointment.setPatient(patientRepository.findById(patientId).orElse(null));
        appointment.setDoctor(doctorRepository.findById(doctorId).orElse(null));

        appointmentRepository.save(appointment);
        ra.addFlashAttribute("success", "Appointment saved");
        return "redirect:/admin/appointments";
    }

    // UPDATE (open form with old data)
    @GetMapping("/admin/appointments/edit/{id}")
    public String adminEditForm(@PathVariable Long id, Model model) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);

        if (appointment == null) {
            return "redirect:/admin/appointments";
        }

        model.addAttribute("appointment", appointment);
        addAdminFormLists(model);
        return "admin/appointment-form";
    }

    // DELETE
    @PostMapping("/admin/appointments/delete/{id}")
    public String adminDelete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            appointmentRepository.deleteById(id);
            ra.addFlashAttribute("success", "Appointment deleted");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Cannot delete this appointment, a bill is made for it");
        }
        return "redirect:/admin/appointments";
    }

    private void addAdminFormLists(Model model) {
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("doctors", doctorRepository.findAll());
        model.addAttribute("timeSlots", timeSlots);
        model.addAttribute("statusList", statusList);
    }

    // ================= USER (PATIENT) PANEL =================

    // READ (only my appointments)
    @GetMapping("/user/appointments")
    public String userList(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedPatient");

        model.addAttribute("appointments", appointmentRepository.findByPatientId(patient.getId()));
        return "user/appointments";
    }

    // CREATE (open empty form)
    @GetMapping("/user/appointments/new")
    public String userNewForm(Model model) {
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("doctors", doctorRepository.findAll());
        model.addAttribute("timeSlots", timeSlots);
        return "user/appointment-form";
    }

    // CREATE and UPDATE
    @PostMapping("/user/appointments/save")
    public String userSave(@ModelAttribute Appointment appointment, @RequestParam Long doctorId,
            HttpSession session, RedirectAttributes ra) {

        Patient loggedPatient = (Patient) session.getAttribute("loggedPatient");

        // if this is an update, check that it is my appointment and still pending
        if (appointment.getId() != null) {
            Appointment old = appointmentRepository.findById(appointment.getId()).orElse(null);

            if (old == null || !old.getPatient().getId().equals(loggedPatient.getId())
                    || !old.getStatus().equals("Pending")) {
                ra.addFlashAttribute("error", "You cannot change this appointment");
                return "redirect:/user/appointments";
            }
        }

        appointment.setPatient(patientRepository.findById(loggedPatient.getId()).orElse(null));
        appointment.setDoctor(doctorRepository.findById(doctorId).orElse(null));
        appointment.setStatus("Pending");

        appointmentRepository.save(appointment);
        ra.addFlashAttribute("success", "Appointment saved, please wait for confirmation");
        return "redirect:/user/appointments";
    }

    // UPDATE (open form with old data)
    @GetMapping("/user/appointments/edit/{id}")
    public String userEditForm(@PathVariable Long id, HttpSession session, Model model,
            RedirectAttributes ra) {

        Patient loggedPatient = (Patient) session.getAttribute("loggedPatient");
        Appointment appointment = appointmentRepository.findById(id).orElse(null);

        if (appointment == null || !appointment.getPatient().getId().equals(loggedPatient.getId())
                || !appointment.getStatus().equals("Pending")) {
            ra.addFlashAttribute("error", "You cannot change this appointment");
            return "redirect:/user/appointments";
        }

        model.addAttribute("appointment", appointment);
        model.addAttribute("doctors", doctorRepository.findAll());
        model.addAttribute("timeSlots", timeSlots);
        return "user/appointment-form";
    }

    // DELETE (cancel)
    @PostMapping("/user/appointments/cancel/{id}")
    public String userCancel(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {

        Patient loggedPatient = (Patient) session.getAttribute("loggedPatient");
        Appointment appointment = appointmentRepository.findById(id).orElse(null);

        if (appointment == null || !appointment.getPatient().getId().equals(loggedPatient.getId())
                || !appointment.getStatus().equals("Pending")) {
            ra.addFlashAttribute("error", "You cannot cancel this appointment");
            return "redirect:/user/appointments";
        }

        try {
            appointmentRepository.deleteById(id);
            ra.addFlashAttribute("success", "Appointment cancelled");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "You cannot cancel this appointment");
        }
        return "redirect:/user/appointments";
    }
}
