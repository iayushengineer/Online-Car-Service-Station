package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dao.EmployeeDao;
import com.app.pojos.Employee;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EmployeeService implements IEmployeeService {

    @Autowired
    private EmployeeDao employeeDao;

    public EmployeeService() {
    }

    @Override
    public Employee findById(int id) {
        Optional<Employee> employee = employeeDao.findById(id);
        return employee.orElse(null);
    }

    @Override
    public List<Employee> getAllByVendorId(int vendorId) {
        return employeeDao.findAllByVendorId(vendorId);
    }

    @Override
    public Employee addEmployee(Employee newEmployee) {
        return employeeDao.save(newEmployee);
    }

    @Override
    public Employee getByEmailId(String emailId) {
        Optional<Employee> employee = employeeDao.findByEmail(emailId);
        return employee.orElse(null);
    }

    // ADDED: Method called by EmployeeController
    public Employee saveEmployee(Employee employee) {
        return employeeDao.save(employee);
    }

    // ADDED: Alias for getByEmailId (used by AuthController & EmployeeController)
    public Employee findByEmail(String email) {
        return getByEmailId(email);
    }

    public List<Employee> findAll() {
        return employeeDao.findAll();
    }
}