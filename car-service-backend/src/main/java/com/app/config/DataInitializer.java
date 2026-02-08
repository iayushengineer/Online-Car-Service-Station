package com.app.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.app.dao.*;
import com.app.pojos.*;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Value("${app.data.initialize}")
    private boolean initializeData;

    @Autowired private UserDao userDao;
    @Autowired private AdminDao adminDao;
    @Autowired private VendorDao vendorDao;
    @Autowired private EmployeeDao employeeDao;
    @Autowired private CustomerDao customerDao;
    @Autowired private ServicePackageDao servicePackageDao;
    @Autowired private StockDao stockDao;
    @Autowired private OfferDao offerDao;
    @Autowired private ServiceRequestDao serviceRequestDao;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (initializeData) {
            initializeSampleData();
        }
    }

    private void initializeSampleData() {
        // Skip if data already exists
        if (userDao.count() > 0) {
            return;
        }

        System.out.println("🚀 Initializing sample data...");

        // Create Users
        User adminUser = createUser("admin@cs.com", "Admin@123", User.UserType.ADMIN, User.Role.ADMIN);
        User vendorUser = createUser("vendor@cs.com", "Vendor@123", User.UserType.VENDOR, User.Role.USER);
        User employeeUser = createUser("employee@cs.com", "Employee@123", User.UserType.EMPLOYEE, User.Role.USER);
        User customerUser = createUser("customer@cs.com", "Customer@123", User.UserType.CUSTOMER, User.Role.USER);

        // Create Admin
        Admin admin = new Admin();
        admin.setUser(adminUser);
        admin.setName("System Administrator");
        adminDao.save(admin);

        // Create Vendor
        Vendor vendor = new Vendor();
        vendor.setUser(vendorUser);
        vendor.setName("AutoCare Services");
        vendor.setAddress("123 Main Street, Mumbai");
        vendor.setContact("9876543210");
        Vendor savedVendor = vendorDao.save(vendor);

        // Create Employee
        Employee employee = new Employee();
        employee.setUser(employeeUser);
        employee.setName("Rajesh Kumar");
        employee.setBirthDate(LocalDate.of(1990, 5, 15));
        employee.setVendor(savedVendor);
        Employee savedEmployee = employeeDao.save(employee);

        // Create Customer
        Customer customer = new Customer();
        customer.setUser(customerUser);
        customer.setName("John Doe");
        customer.setBirthDate(LocalDate.of(1985, 3, 25));
        customer.setContact("9123456789");
        customer.setAddress("789 Customer Lane, Delhi");
        customer.setEmployee(savedEmployee);
        customerDao.save(customer);

        // Create Service Packages
        ServicePackage basic = new ServicePackage();
        basic.setPackageName("Basic Service");
        basic.setPackageDescription("Oil change, filter replacement, basic inspection");
        basic.setPackagePrice(2500.00);
        servicePackageDao.save(basic);

        ServicePackage premium = new ServicePackage();
        premium.setPackageName("Premium Service");
        premium.setPackageDescription("Complete service including engine tune-up, brake check");
        premium.setPackagePrice(5000.00);
        servicePackageDao.save(premium);

        ServicePackage full = new ServicePackage();
        full.setPackageName("Full Service");
        full.setPackageDescription("Comprehensive service with all checks and replacements");
        full.setPackagePrice(8000.00);
        servicePackageDao.save(full);

        // Create Stock Items
        Stock oil = new Stock();
        oil.setItemName("Engine Oil 5W-30");
        oil.setDescription("Synthetic engine oil");
        oil.setPrice(899.00);
        oil.setQuantity(50);
        oil.setCategory("Oil");
        stockDao.save(oil);

        Stock filter = new Stock();
        filter.setItemName("Oil Filter");
        filter.setDescription("Premium oil filter");
        filter.setPrice(299.00);
        filter.setQuantity(100);
        filter.setCategory("Filter");
        stockDao.save(filter);

        Stock brakes = new Stock();
        brakes.setItemName("Brake Pads");
        brakes.setDescription("Ceramic brake pads");
        brakes.setPrice(1200.00);
        brakes.setQuantity(20);
        brakes.setCategory("Brakes");
        stockDao.save(brakes);

        System.out.println("✅ Sample data initialized successfully!");
        System.out.println("\n📋 Login Credentials:");
        System.out.println("Admin: admin@cs.com / Admin@123");
        System.out.println("Vendor: vendor@cs.com / Vendor@123");
        System.out.println("Employee: employee@cs.com / Employee@123");
        System.out.println("Customer: customer@cs.com / Customer@123");
    }

    private User createUser(String email, String password, User.UserType userType, User.Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setUserType(userType);
        user.setRole(role);
        user.setActive(1);
        return userDao.save(user);
    }
}