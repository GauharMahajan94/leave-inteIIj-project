package com.example.leave.controller;

import com.example.leave.model.Admin;
import com.example.leave.model.Employee;
import com.example.leave.model.LeaveRequest;
import com.example.leave.repository.EmployeeRepository;
import com.example.leave.service.AdminService;
import com.example.leave.service.LeaveService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private LeaveService leaveService;

    @Autowired
    private EmployeeRepository employeeRepository;   // <-- IMPORTANT

    // Admin Login Page
    @GetMapping("/login")
    public String loginPage() {
        return "admin-login";
    }

    // Admin login check
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        Admin admin = adminService.login(username, password);

        if (admin == null) {
            model.addAttribute("error", "Invalid Credentials");
            return "admin-login";
        }

        session.setAttribute("admin", admin);
        return "redirect:/admin/dashboard";
    }

    // Admin Dashboard + all leave requests
    @GetMapping("/dashboard")
    public String adminDashboard(HttpSession session, Model model) {

        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) return "redirect:/admin/login";

        List<LeaveRequest> leaves = leaveService.getAllLeaves();
        model.addAttribute("leaves", leaves);

        return "admin-dashboard";
    }

    // Approve Leave
    @GetMapping("/approve/{id}")
    public String approve(@PathVariable Integer id) {
        leaveService.updateStatus(id, "APPROVED");
        return "redirect:/admin/dashboard";
    }

    // Reject Leave
    @GetMapping("/reject/{id}")
    public String reject(@PathVariable Integer id) {
        leaveService.updateStatus(id, "REJECTED");
        return "redirect:/admin/dashboard";
    }

    // -------- ADD EMPLOYEE FEATURE --------

    // Show Add Employee Page
    @GetMapping("/add-employee")
    public String addEmployeePage() {
        return "add-employee";
    }

    // Add Employee Handler
    @PostMapping("/add-employee")
    public String addEmployee(@RequestParam String name,
                              @RequestParam String email,
                              @RequestParam String password,
                              Model model) {

        try {
            Employee emp = new Employee(name, email, password);
            employeeRepository.save(emp);
            model.addAttribute("success", "Employee added successfully!");
        } catch (Exception e) {
            model.addAttribute("error", "Email already exists!");
        }

        return "add-employee";
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }
}
