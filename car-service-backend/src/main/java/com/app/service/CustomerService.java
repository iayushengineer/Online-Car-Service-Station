package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dao.CustomerDao;
import com.app.pojos.Customer;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService implements ICustomerService {

    @Autowired
    private CustomerDao customerDao;

    @Override
    public Customer findById(int id) {
        Optional<Customer> customer = customerDao.findById(id);
        return customer.orElse(null);
    }

    @Override
    public Customer addCustomer(Customer newCustomer) {
        return customerDao.save(newCustomer);
    }

    @Override
    public Customer getByEmailId(String email) {
        Optional<Customer> customer = customerDao.findByEmail(email);
        return customer.orElse(null);
    }

    // ADDED: Method called by EmployeeController
    public List<Customer> findByEmployeeId(int employeeId) {
        return customerDao.findByEmployeeId(employeeId);
    }

    // ADDED: Method called by CustomerController
    public Customer saveCustomer(Customer customer) {
        return customerDao.save(customer);
    }

    // ADDED: Alias for getByEmailId (used by AuthController)
    public Customer findByEmail(String email) {
        return getByEmailId(email);
    }

    public List<Customer> findAll() {
        return customerDao.findAll();
    }
}