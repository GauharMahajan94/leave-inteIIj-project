package com.example.leave.service;

import com.example.leave.model.Employee;
import com.example.leave.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    // LOGIN FUNCTION
    public Employee login(String email, String password) {
        return employeeRepository.findByEmailAndPassword(email, password);
    }

    public Employee getById(Integer id) {
        return employeeRepository.findById(id).orElse(null);
    }
}
