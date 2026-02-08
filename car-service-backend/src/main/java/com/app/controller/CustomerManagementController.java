package com.app.controller;

import com.app.dto.*;
import com.app.pojos.Customer;
import com.app.pojos.Employee;
import com.app.pojos.User;
import com.app.service.CustomerService;
import com.app.service.EmployeeService;
import com.app.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/customermanagement")
@CrossOrigin(origins = "http://localhost:3000")
public class CustomerManagementController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    // GET ALL CUSTOMERS ASSIGNED TO AN EMPLOYEE
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<CustomerDTO>>> getCustomersByEmployee(
            @PathVariable Integer employeeId) {
        try {
            List<Customer> customers = customerService.findByEmployeeId(employeeId);
            List<CustomerDTO> customerDTOs = customers.stream()
                    .map(this::convertToCustomerDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(customerDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching customers: " + e.getMessage()));
        }
    }

    // GET ALL CUSTOMERS FOR A VENDOR (through employees)
    @GetMapping("/vendor/{vendorId}")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<CustomerDTO>>> getCustomersByVendor(
            @PathVariable Integer vendorId) {
        try {
            // Get all employees for this vendor
            List<Employee> employees = employeeService.getAllByVendorId(vendorId);

            // Get customers for each employee
            List<Customer> customers = employees.stream()
                    .flatMap(employee -> customerService.findByEmployeeId(employee.getId()).stream())
                    .collect(Collectors.toList());

            List<CustomerDTO> customerDTOs = customers.stream()
                    .map(this::convertToCustomerDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(customerDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching customers: " + e.getMessage()));
        }
    }

    // CREATE NEW CUSTOMER (Employee creates customer)
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<CustomerDTO>> createCustomer(
            @Valid @RequestBody CustomerCreateDTO createDTO) {
        try {
            // Check if email already exists
            if (userService.existsByEmail(createDTO.getEmail())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Email already exists: " + createDTO.getEmail()));
            }

            // Validate employee exists if provided
            Employee employee = null;
            if (createDTO.getEmployeeId() != null) {
                employee = employeeService.findById(createDTO.getEmployeeId());
                if (employee == null) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(ApiResponse.error("Employee not found with id: " + createDTO.getEmployeeId()));
                }
            }

            // Create user account for customer
            User user = new User();
            user.setEmail(createDTO.getEmail());
            user.setPassword(passwordEncoder.encode(createDTO.getPassword()));
            user.setFirstName(createDTO.getFirstName());
            user.setLastName(createDTO.getLastName());
            user.setUserType(User.UserType.CUSTOMER);
            user.setRole(User.Role.CUSTOMER);
            user.setActive(1);

            User savedUser = userService.saveUser(user);

            // Create customer profile
            Customer customer = new Customer();
            customer.setUser(savedUser);
            customer.setName(createDTO.getName());
            customer.setBirthDate(createDTO.getBirthDate());
            customer.setContact(createDTO.getContact());
            customer.setAddress(createDTO.getAddress());
            customer.setEmployee(employee);

            Customer savedCustomer = customerService.addCustomer(customer);
            CustomerDTO customerDTO = convertToCustomerDTO(savedCustomer);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(customerDTO, "Customer created successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error creating customer: " + e.getMessage()));
        }
    }

    // UPDATE CUSTOMER PROFILE
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<CustomerDTO>> updateCustomer(
            @PathVariable Integer id,
            @Valid @RequestBody CustomerUpdateDTO updateDTO) {
        try {
            Customer customer = customerService.findById(id);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Customer not found with id: " + id));
            }

            // Update customer details
            customer.setName(updateDTO.getName());
            customer.setBirthDate(updateDTO.getBirthDate());
            customer.setContact(updateDTO.getContact());
            customer.setAddress(updateDTO.getAddress());

            // Update assigned employee if changed
            if (updateDTO.getEmployeeId() != null &&
                    (customer.getEmployee() == null
                            || !customer.getEmployee().getId().equals(updateDTO.getEmployeeId()))) {
                Employee employee = employeeService.findById(updateDTO.getEmployeeId());
                if (employee != null) {
                    customer.setEmployee(employee);
                }
            }

            Customer updatedCustomer = customerService.saveCustomer(customer);
            CustomerDTO customerDTO = convertToCustomerDTO(updatedCustomer);

            return ResponseEntity.ok(ApiResponse.success(customerDTO, "Customer updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating customer: " + e.getMessage()));
        }
    }

    // ASSIGN CUSTOMER TO EMPLOYEE
    @PutMapping("/{customerId}/assign/{employeeId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<CustomerDTO>> assignCustomerToEmployee(
            @PathVariable Integer customerId,
            @PathVariable Integer employeeId) {
        try {
            Customer customer = customerService.findById(customerId);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Customer not found with id: " + customerId));
            }

            Employee employee = employeeService.findById(employeeId);
            if (employee == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Employee not found with id: " + employeeId));
            }

            customer.setEmployee(employee);
            Customer updatedCustomer = customerService.saveCustomer(customer);
            CustomerDTO customerDTO = convertToCustomerDTO(updatedCustomer);

            return ResponseEntity.ok(ApiResponse.success(customerDTO, "Customer assigned to employee successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error assigning customer: " + e.getMessage()));
        }
    }

    // GET CUSTOMER DETAILS
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<CustomerDTO>> getCustomerById(@PathVariable Integer id) {
        try {
            Customer customer = customerService.findById(id);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Customer not found with id: " + id));
            }

            CustomerDTO customerDTO = convertToCustomerDTO(customer);
            return ResponseEntity.ok(ApiResponse.success(customerDTO));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching customer: " + e.getMessage()));
        }
    }

    // SEARCH CUSTOMERS
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<CustomerDTO>>> searchCustomers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String contact,
            @RequestParam(required = false) Integer employeeId) {
        try {
            List<Customer> customers;

            if (employeeId != null) {
                customers = customerService.findByEmployeeId(employeeId);
            } else {
                customers = customerService.findAll();
            }

            // Apply filters
            if (name != null && !name.trim().isEmpty()) {
                String searchTerm = name.toLowerCase();
                customers = customers.stream()
                        .filter(c -> c.getName().toLowerCase().contains(searchTerm))
                        .collect(Collectors.toList());
            }

            if (email != null && !email.trim().isEmpty()) {
                String searchTerm = email.toLowerCase();
                customers = customers.stream()
                        .filter(c -> c.getUser() != null &&
                                c.getUser().getEmail().toLowerCase().contains(searchTerm))
                        .collect(Collectors.toList());
            }

            if (contact != null && !contact.trim().isEmpty()) {
                customers = customers.stream()
                        .filter(c -> c.getContact() != null &&
                                c.getContact().contains(contact))
                        .collect(Collectors.toList());
            }

            List<CustomerDTO> customerDTOs = customers.stream()
                    .map(this::convertToCustomerDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(customerDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error searching customers: " + e.getMessage()));
        }
    }

    // Helper method
    private CustomerDTO convertToCustomerDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setBirthDate(customer.getBirthDate());
        dto.setContact(customer.getContact());
        dto.setAddress(customer.getAddress());
        dto.setEmail(customer.getUser() != null ? customer.getUser().getEmail() : null);
        dto.setEmployeeId(customer.getEmployee() != null ? customer.getEmployee().getId() : null);
        return dto;
    }

    // DTO for creating customer
    public static class CustomerCreateDTO {
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String name;
        private LocalDate birthDate;
        private String contact;
        private String address;
        private Integer employeeId;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public LocalDate getBirthDate() { return birthDate; }
        public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
        public String getContact() { return contact; }
        public void setContact(String contact) { this.contact = contact; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public Integer getEmployeeId() { return employeeId; }
        public void setEmployeeId(Integer employeeId) { this.employeeId = employeeId; }
    }

    // DTO for updating customer
    public static class CustomerUpdateDTO {
        private String name;
        private LocalDate birthDate;
        private String contact;
        private String address;
        private Integer employeeId;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public LocalDate getBirthDate() { return birthDate; }
        public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
        public String getContact() { return contact; }
        public void setContact(String contact) { this.contact = contact; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public Integer getEmployeeId() { return employeeId; }
        public void setEmployeeId(Integer employeeId) { this.employeeId = employeeId; }
    }
}