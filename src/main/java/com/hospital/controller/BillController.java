package com.hospital.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.model.Appointment;
import com.hospital.model.Bill;
import com.hospital.model.Patient;
import com.hospital.payment.CardPayment;
import com.hospital.payment.CashPayment;
import com.hospital.payment.MobilePayment;
import com.hospital.payment.PaymentMethod;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.BillRepository;

import jakarta.servlet.http.HttpSession;

// Billing: admin makes the bill, patient pays it
@Controller
public class BillController {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    // ================= ADMIN PANEL =================

    // READ
    @GetMapping("/admin/bills")
    public String adminList(Model model) {
        model.addAttribute("bills", billRepository.findAll());
        return "admin/bills";
    }

    // CREATE (open empty form)
    @GetMapping("/admin/bills/new")
    public String adminNewForm(Model model) {
        model.addAttribute("bill", new Bill());
        model.addAttribute("appointments", appointmentRepository.findAll());
        return "admin/bill-form";
    }

    // CREATE and UPDATE
    @PostMapping("/admin/bills/save")
    public String adminSave(@RequestParam(required = false) Long id, @RequestParam Long appointmentId,
            @RequestParam double amount, RedirectAttributes ra) {

        Bill bill;

        if (id == null) {
            // new bill
            bill = new Bill();
            bill.setStatus("Unpaid");
            bill.setPaymentMethod("-");
        } else {
            bill = billRepository.findById(id).orElse(null);
            if (bill == null) {
                return "redirect:/admin/bills";
            }
        }

        // a paid bill cannot be changed
        if (bill.getStatus().equals("Paid")) {
            ra.addFlashAttribute("error", "This bill is already paid, it cannot be changed");
            return "redirect:/admin/bills";
        }

        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        bill.setAppointment(appointment);
        bill.setAmount(amount);
        bill.setTotal(amount);

        billRepository.save(bill);
        ra.addFlashAttribute("success", "Bill saved");
        return "redirect:/admin/bills";
    }

    // UPDATE (open form with old data)
    @GetMapping("/admin/bills/edit/{id}")
    public String adminEditForm(@PathVariable Long id, Model model) {
        Bill bill = billRepository.findById(id).orElse(null);

        if (bill == null) {
            return "redirect:/admin/bills";
        }

        model.addAttribute("bill", bill);
        model.addAttribute("appointments", appointmentRepository.findAll());
        return "admin/bill-form";
    }

    // DELETE
    @PostMapping("/admin/bills/delete/{id}")
    public String adminDelete(@PathVariable Long id, RedirectAttributes ra) {
        billRepository.deleteById(id);
        ra.addFlashAttribute("success", "Bill deleted");
        return "redirect:/admin/bills";
    }

    // ================= USER (PATIENT) PANEL =================

    // READ (only my bills)
    @GetMapping("/user/bills")
    public String userList(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedPatient");

        model.addAttribute("bills", billRepository.findByAppointmentPatientId(patient.getId()));
        return "user/bills";
    }

    // open the pay page
    @GetMapping("/user/bills/pay/{id}")
    public String payForm(@PathVariable Long id, HttpSession session, Model model,
            RedirectAttributes ra) {

        Bill bill = findMyUnpaidBill(id, session);

        if (bill == null) {
            ra.addFlashAttribute("error", "This bill cannot be paid");
            return "redirect:/user/bills";
        }

        model.addAttribute("bill", bill);
        return "user/pay";
    }

    // pay the bill
    @PostMapping("/user/bills/pay/{id}")
    public String pay(@PathVariable Long id, @RequestParam String method, HttpSession session,
            RedirectAttributes ra) {

        Bill bill = findMyUnpaidBill(id, session);

        if (bill == null) {
            ra.addFlashAttribute("error", "This bill cannot be paid");
            return "redirect:/user/bills";
        }

        // POLYMORPHISM: pm can be cash, card or mobile, the same method call gives different result
        PaymentMethod pm = getPaymentMethod(method);

        bill.setPaymentMethod(pm.getName());
        bill.setTotal(pm.calculateTotal(bill.getAmount()));
        bill.setStatus("Paid");

        billRepository.save(bill);
        ra.addFlashAttribute("success", "Payment done by " + pm.getName());
        return "redirect:/user/bills";
    }

    // gives the correct payment class for the selected method
    private PaymentMethod getPaymentMethod(String method) {
        if (method.equals("card")) {
            return new CardPayment();
        } else if (method.equals("mobile")) {
            return new MobilePayment();
        } else {
            return new CashPayment();
        }
    }

    // finds the bill only if it belongs to the logged patient and is unpaid
    private Bill findMyUnpaidBill(Long id, HttpSession session) {
        Patient loggedPatient = (Patient) session.getAttribute("loggedPatient");
        Bill bill = billRepository.findById(id).orElse(null);

        if (bill == null) {
            return null;
        }
        if (!bill.getAppointment().getPatient().getId().equals(loggedPatient.getId())) {
            return null;
        }
        if (!bill.getStatus().equals("Unpaid")) {
            return null;
        }
        return bill;
    }
}
