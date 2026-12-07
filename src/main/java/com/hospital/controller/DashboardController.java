package com.hospital.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hospital.model.Admin;
import com.hospital.model.Appointment;
import com.hospital.model.Bill;
import com.hospital.model.Patient;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.BillRepository;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;

import jakarta.servlet.http.HttpSession;

// Dashboard page of admin panel and user panel
@Controller
public class DashboardController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private BillRepository billRepository;

    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loggedAdmin");

        model.addAttribute("admin", admin);
        model.addAttribute("totalPatients", patientRepository.count());
        model.addAttribute("totalDoctors", doctorRepository.count());
        model.addAttribute("totalDepartments", departmentRepository.count());
        model.addAttribute("totalAppointments", appointmentRepository.count());
        model.addAttribute("unpaidBills", billRepository.countByStatus("Unpaid"));
        return "admin/dashboard";
    }

    @GetMapping("/user/dashboard")
    public String userDashboard(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedPatient");

        List<Appointment> myAppointments = appointmentRepository.findByPatientId(patient.getId());
        int pending = 0;
        for (Appointment a : myAppointments) {
            if (a.getStatus().equals("Pending")) {
                pending++;
            }
        }

        List<Bill> myBills = billRepository.findByAppointmentPatientId(patient.getId());
        int unpaid = 0;
        for (Bill b : myBills) {
            if (b.getStatus().equals("Unpaid")) {
                unpaid++;
            }
        }

        model.addAttribute("patient", patient);
        model.addAttribute("totalAppointments", myAppointments.size());
        model.addAttribute("pendingAppointments", pending);
        model.addAttribute("unpaidBills", unpaid);
        return "user/dashboard";
    }
}
