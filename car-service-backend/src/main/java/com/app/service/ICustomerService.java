package com.app.service;

import com.app.pojos.Customer;

public interface ICustomerService {
    Customer findById(int id);

    Customer addCustomer(Customer newCustomer);

    Customer getByEmailId(String email);

    // ADDED
    java.util.List<Customer> findByEmployeeId(int employeeId);

    Customer saveCustomer(Customer customer);

    Customer findByEmail(String email);

    java.util.List<Customer> findAll();
}