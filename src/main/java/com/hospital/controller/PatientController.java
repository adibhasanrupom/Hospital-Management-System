package com.hospital.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.model.Patient;
import com.hospital.repository.PatientRepository;

import jakarta.servlet.http.HttpSession;

// Everything about patients: register, admin CRUD and user profile
@Controller
public class PatientController {

    @Autowired
    private PatientRepository patientRepository;

    // ---------- register (CREATE by the patient himself) ----------
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute Patient patient, Model model, RedirectAttributes ra) {

        // username must be different for every patient
        if (patientRepository.findByUsername(patient.getUsername()) != null) {
            model.addAttribute("error", "This username is already taken");
            return "register";
        }

        patientRepository.save(patient);
        ra.addFlashAttribute("success", "Account created, now you can login");
        return "redirect:/login";
    }

    // ---------- admin panel ----------

    // READ
    @GetMapping("/admin/patients")
    public String list(Model model) {
        model.addAttribute("patients", patientRepository.findAll());
        return "admin/patients";
    }

    // CREATE (open empty form)
    @GetMapping("/admin/patients/new")
    public String newForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "admin/patient-form";
    }

    // CREATE and UPDATE
    @PostMapping("/admin/patients/save")
    public String save(@ModelAttribute Patient patient, Model model, RedirectAttributes ra) {

        Patient same = patientRepository.findByUsername(patient.getUsername());
        if (same != null && !same.getId().equals(patient.getId())) {
            model.addAttribute("error", "This username is already taken");
            return "admin/patient-form";
        }

        patientRepository.save(patient);
        ra.addFlashAttribute("success", "Patient saved");
        return "redirect:/admin/patients";
    }

    // UPDATE (open form with old data)
    @GetMapping("/admin/patients/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Patient patient = patientRepository.findById(id).orElse(null);

        if (patient == null) {
            return "redirect:/admin/patients";
        }

        model.addAttribute("patient", patient);
        return "admin/patient-form";
    }

    // DELETE
    @PostMapping("/admin/patients/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            patientRepository.deleteById(id);
            ra.addFlashAttribute("success", "Patient deleted");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Cannot delete this patient, he/she has appointments");
        }
        return "redirect:/admin/patients";
    }

    // ---------- user panel (own profile) ----------

    // READ
    @GetMapping("/user/profile")
    public String profile(HttpSession session, Model model) {
        Patient loggedPatient = (Patient) session.getAttribute("loggedPatient");
        Patient patient = patientRepository.findById(loggedPatient.getId()).orElse(loggedPatient);

        model.addAttribute("patient", patient);
        return "user/profile";
    }

    // UPDATE
    @PostMapping("/user/profile")
    public String updateProfile(@ModelAttribute Patient patient, HttpSession session,
            RedirectAttributes ra) {

        Patient loggedPatient = (Patient) session.getAttribute("loggedPatient");

        // id and username cannot be changed by the patient
        patient.setId(loggedPatient.getId());
        patient.setUsername(loggedPatient.getUsername());

        patientRepository.save(patient);
        session.setAttribute("loggedPatient", patient);

        ra.addFlashAttribute("success", "Profile updated");
        return "redirect:/user/profile";
    }
}
