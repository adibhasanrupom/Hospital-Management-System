package com.hospital.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.model.Department;
import com.hospital.repository.DepartmentRepository;

// CRUD for departments (admin only)
@Controller
public class DepartmentController {

    @Autowired
    private DepartmentRepository departmentRepository;

    // READ
    @GetMapping("/admin/departments")
    public String list(Model model) {
        model.addAttribute("departments", departmentRepository.findAll());
        return "admin/departments";
    }

    // CREATE (open empty form)
    @GetMapping("/admin/departments/new")
    public String newForm(Model model) {
        model.addAttribute("department", new Department());
        return "admin/department-form";
    }

    // CREATE and UPDATE (save works for both, if id is empty it adds new)
    @PostMapping("/admin/departments/save")
    public String save(@ModelAttribute Department department, RedirectAttributes ra) {
        departmentRepository.save(department);
        ra.addFlashAttribute("success", "Department saved");
        return "redirect:/admin/departments";
    }

    // UPDATE (open form with old data)
    @GetMapping("/admin/departments/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Department department = departmentRepository.findById(id).orElse(null);

        if (department == null) {
            return "redirect:/admin/departments";
        }

        model.addAttribute("department", department);
        return "admin/department-form";
    }

    // DELETE
    @PostMapping("/admin/departments/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            departmentRepository.deleteById(id);
            ra.addFlashAttribute("success", "Department deleted");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Cannot delete this department, some doctors are using it");
        }
        return "redirect:/admin/departments";
    }
}
