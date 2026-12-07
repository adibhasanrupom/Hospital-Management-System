package com.hospital.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.model.Department;
import com.hospital.model.Doctor;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;

// CRUD for doctors (admin only)
@Controller
public class DoctorController {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    // READ
    @GetMapping("/admin/doctors")
    public String list(Model model) {
        model.addAttribute("doctors", doctorRepository.findAll());
        return "admin/doctors";
    }

    // CREATE (open empty form)
    @GetMapping("/admin/doctors/new")
    public String newForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        model.addAttribute("departments", departmentRepository.findAll());
        return "admin/doctor-form";
    }

    // CREATE and UPDATE
    @PostMapping("/admin/doctors/save")
    public String save(@ModelAttribute Doctor doctor, @RequestParam Long departmentId,
            RedirectAttributes ra) {

        Department department = departmentRepository.findById(departmentId).orElse(null);
        doctor.setDepartment(department);

        doctorRepository.save(doctor);
        ra.addFlashAttribute("success", "Doctor saved");
        return "redirect:/admin/doctors";
    }

    // UPDATE (open form with old data)
    @GetMapping("/admin/doctors/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Doctor doctor = doctorRepository.findById(id).orElse(null);

        if (doctor == null) {
            return "redirect:/admin/doctors";
        }

        model.addAttribute("doctor", doctor);
        model.addAttribute("departments", departmentRepository.findAll());
        return "admin/doctor-form";
    }

    // DELETE
    @PostMapping("/admin/doctors/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            doctorRepository.deleteById(id);
            ra.addFlashAttribute("success", "Doctor deleted");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Cannot delete this doctor, he/she has appointments");
        }
        return "redirect:/admin/doctors";
    }
}
