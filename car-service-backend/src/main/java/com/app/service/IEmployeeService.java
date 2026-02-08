package com.app.service;

import java.util.List;

import com.app.pojos.Employee;

public interface IEmployeeService {
    Employee findById(int id);

    List<Employee> getAllByVendorId(int vendorId);

    Employee addEmployee(Employee newEmployee);

    Employee getByEmailId(String emailId);

    // ADDED
    Employee saveEmployee(Employee employee);

    Employee findByEmail(String email);

    List<Employee> findAll();
}