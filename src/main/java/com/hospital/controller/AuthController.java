package com.hospital.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.hospital.model.Admin;
import com.hospital.model.Patient;
import com.hospital.repository.AdminRepository;
import com.hospital.repository.PatientRepository;

import jakarta.servlet.http.HttpSession;

// Home page, admin login, patient login and logout
@Controller
public class AuthController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PatientRepository patientRepository;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    // ---------- patient (user) login ----------
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
            HttpSession session, Model model) {

        Patient patient = patientRepository.findByUsernameAndPassword(username, password);

        if (patient == null) {
            model.addAttribute("error", "Wrong username or password");
            return "login";
        }

        session.setAttribute("loggedPatient", patient);
        return "redirect:/user/dashboard";
    }

    // ---------- admin login ----------
    @GetMapping("/admin/login")
    public String adminLoginPage() {
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam String username, @RequestParam String password,
            HttpSession session, Model model) {

        Admin admin = adminRepository.findByUsernameAndPassword(username, password);

        if (admin == null) {
            model.addAttribute("error", "Wrong username or password");
            return "admin-login";
        }

        session.setAttribute("loggedAdmin", admin);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
