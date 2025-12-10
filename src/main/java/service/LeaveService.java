package com.example.leave.service;

import com.example.leave.model.LeaveRequest;
import com.example.leave.repository.LeaveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class LeaveService {

    @Autowired
    private LeaveRepository leaveRepository;

    //  Leave limits per type
    private final int SICK_LIMIT = 8;
    private final int CASUAL_LIMIT = 6;
    private final int EARNED_LIMIT = 10;

    //  Utility: Calculate number of leave days
    private int calculateDays(LocalDate start, LocalDate end) {
        return (int) (end.toEpochDay() - start.toEpochDay() + 1);
    }

    //  Calculate used leaves by type
    public int getUsedLeaveByType(Integer employeeId, String type) {

        List<LeaveRequest> leaves = leaveRepository.findByEmployeeId(employeeId);
        int total = 0;

        for (LeaveRequest l : leaves) {
            if (l.getLeaveType().equalsIgnoreCase(type)
                    && "APPROVED".equalsIgnoreCase(l.getStatus())) {

                total += calculateDays(l.getStartDate(), l.getEndDate());
            }
        }

        return total;
    }

    //  Get Max Limit for Leave Type
    public int getLimitByType(String type) {

        switch (type) {
            case "Sick Leave":
                return SICK_LIMIT;

            case "Casual Leave":
                return CASUAL_LIMIT;

            case "Earned Leave":
                return EARNED_LIMIT;

            default:
                return 0;
        }
    }

    //  Apply Leave (checking specific leave type limit)
    public LeaveRequest applyLeave(LeaveRequest leave) {

        String type = leave.getLeaveType();
        int appliedDays = calculateDays(leave.getStartDate(), leave.getEndDate());

        int used = getUsedLeaveByType(leave.getEmployee().getId(), type);
        int limit = getLimitByType(type);

        // If exceeded category limit → block
        if (used + appliedDays > limit) {
            return null;  // indicates limit exceeded
        }

        leave.setStatus("PENDING");
        return leaveRepository.save(leave);
    }

    //  Leave History for Employee
    public List<LeaveRequest> getLeavesByEmployee(Integer employeeId) {
        return leaveRepository.findByEmployeeId(employeeId);
    }

    //  Admin: Get ALL leave requests
    public List<LeaveRequest> getAllLeaves() {
        return leaveRepository.findAll();
    }

    // Admin: Approve or Reject
    public void updateStatus(Integer id, String status) {
        LeaveRequest leave = leaveRepository.findById(id).orElse(null);

        if (leave != null) {
            leave.setStatus(status);
            leaveRepository.save(leave);
        }
    }
}
