package com.example.leave.controller;

import com.example.leave.model.Employee;
import com.example.leave.service.EmployeeService;
import com.example.leave.service.LeaveService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private LeaveService leaveService;

    // Show Login Page
    @GetMapping("/")
    public String loginPage() {
        return "login";
    }

    // Validate Login
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        Employee employee = employeeService.login(email, password);

        if (employee == null) {
            model.addAttribute("error", "Invalid Email or Password");
            return "login";
        }

        // store employee in session
        session.setAttribute("employee", employee);

        return "redirect:/dashboard";
    }

    // Dashboard Page
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        Employee employee = (Employee) session.getAttribute("employee");

        if (employee == null) {
            return "redirect:/";
        }

        // ⭐ Fetch per-type used leave counts
        int sickUsed = leaveService.getUsedLeaveByType(employee.getId(), "Sick Leave");
        int casualUsed = leaveService.getUsedLeaveByType(employee.getId(), "Casual Leave");
        int earnedUsed = leaveService.getUsedLeaveByType(employee.getId(), "Earned Leave");

        // ⭐ Send to dashboard.html
        model.addAttribute("employee", employee);

        model.addAttribute("sickUsed", sickUsed);
        model.addAttribute("casualUsed", casualUsed);
        model.addAttribute("earnedUsed", earnedUsed);

        model.addAttribute("sickLimit", 8);
        model.addAttribute("casualLimit", 6);
        model.addAttribute("earnedLimit", 10);

        return "dashboard";
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
