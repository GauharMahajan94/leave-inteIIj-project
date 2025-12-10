package com.example.leave.controller;

import com.example.leave.model.Employee;
import com.example.leave.model.LeaveRequest;
import com.example.leave.service.LeaveService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/leave")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    // Show Apply Page
    @GetMapping("/apply")
    public String applyPage(HttpSession session, Model model) {

        Employee employee = (Employee) session.getAttribute("employee");
        if (employee == null) {
            return "redirect:/";
        }

        // ⭐ Separate leave usage per type
        int sickUsed = leaveService.getUsedLeaveByType(employee.getId(), "Sick Leave");
        int casualUsed = leaveService.getUsedLeaveByType(employee.getId(), "Casual Leave");
        int earnedUsed = leaveService.getUsedLeaveByType(employee.getId(), "Earned Leave");

        // ⭐ Send leave limits too
        model.addAttribute("sickUsed", sickUsed);
        model.addAttribute("casualUsed", casualUsed);
        model.addAttribute("earnedUsed", earnedUsed);

        model.addAttribute("sickLimit", 8);
        model.addAttribute("casualLimit", 6);
        model.addAttribute("earnedLimit", 10);

        model.addAttribute("employee", employee);

        return "apply";
    }

    // Apply Leave
    @PostMapping("/apply")
    public String applyLeave(@RequestParam String leaveType,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                             @RequestParam String reason,
                             HttpSession session,
                             Model model) {

        Employee employee = (Employee) session.getAttribute("employee");
        if (employee == null) {
            return "redirect:/";
        }

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setStartDate(startDate);
        leaveRequest.setEndDate(endDate);
        leaveRequest.setReason(reason);
        leaveRequest.setEmployee(employee);

        // ⭐ Apply leave → returns null if limit exceeded
        LeaveRequest result = leaveService.applyLeave(leaveRequest);

        if (result == null) {

            // ⭐ Send usage again when showing error
            int sickUsed = leaveService.getUsedLeaveByType(employee.getId(), "Sick Leave");
            int casualUsed = leaveService.getUsedLeaveByType(employee.getId(), "Casual Leave");
            int earnedUsed = leaveService.getUsedLeaveByType(employee.getId(), "Earned Leave");

            model.addAttribute("sickUsed", sickUsed);
            model.addAttribute("casualUsed", casualUsed);
            model.addAttribute("earnedUsed", earnedUsed);

            model.addAttribute("sickLimit", 8);
            model.addAttribute("casualLimit", 6);
            model.addAttribute("earnedLimit", 10);

            model.addAttribute("employee", employee);
            model.addAttribute("error", "You exceeded the allowed limit for " + leaveType + "!");

            return "apply";
        }

        return "redirect:/leave/success";
    }

    // Success page
    @GetMapping("/success")
    public String successPage() {
        return "success";
    }

    // Leave History
    @GetMapping("/history")
    public String history(HttpSession session, Model model) {

        Employee employee = (Employee) session.getAttribute("employee");
        if (employee == null) {
            return "redirect:/";
        }

        List<LeaveRequest> list = leaveService.getLeavesByEmployee(employee.getId());
        model.addAttribute("leaves", list);
        model.addAttribute("employee", employee);

        return "history";
    }
}
