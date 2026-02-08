package com.app.controller;

import com.app.dto.*;
import com.app.pojos.Employee;
import com.app.pojos.ServiceRequest;
import com.app.service.CustomerService;
import com.app.service.EmployeeService;
import com.app.service.ServiceRequestService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/employee")
@CrossOrigin(origins = "http://localhost:3000")
@PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR')")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private ServiceRequestService serviceRequestService;
    @Autowired
    private com.app.service.UserService userService;
    @Autowired
    private com.app.service.ServicePackageService servicePackageService;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    // Helper to get current logged-in employee
    private Employee getCurrentEmployee() {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        String email = auth.getName();
        return employeeService.findByEmail(email);
    }

    @GetMapping("/profile/{email}")
    public ResponseEntity<ApiResponse<EmployeeDTO>> getProfile(@PathVariable String email) {
        try {
            Employee employee = employeeService.findByEmail(email);
            if (employee == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Employee not found"));
            }
            EmployeeDTO employeeDTO = convertToEmployeeDTO(employee);
            return ResponseEntity.ok(ApiResponse.success(employeeDTO));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching profile: " + e.getMessage()));
        }
    }

    // --- CUSTOMER MANAGEMENT ---

    // GET ALL CUSTOMERS (Assigned to logged-in employee)
    @GetMapping("/customerlist")
    public ResponseEntity<ApiResponse<List<CustomerDTO>>> getAllCustomers() {
        try {
            Employee currentEmployee = getCurrentEmployee();
            if (currentEmployee == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            List<com.app.pojos.Customer> customers = customerService.findByEmployeeId(currentEmployee.getId());
            List<CustomerDTO> customerDTOs = customers.stream()
                    .map(this::convertToCustomerDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(customerDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching customer list: " + e.getMessage()));
        }
    }

    // GET CUSTOMER BY ID
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<CustomerDTO>> getCustomerById(@PathVariable Integer customerId) {
        try {
            com.app.pojos.Customer customer = customerService.findById(customerId);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Customer not found"));
            }
            return ResponseEntity.ok(ApiResponse.success(convertToCustomerDTO(customer)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching customer: " + e.getMessage()));
        }
    }

    // ADD NEW CUSTOMER
    @PostMapping("/customer/signup")
    public ResponseEntity<ApiResponse<String>> addCustomer(@RequestBody CustomerCreateDTO createDTO) {
        try {
            if (userService.existsByEmail(createDTO.getEmail())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Email already exists"));
            }

            // Create User entity
            com.app.pojos.User user = new com.app.pojos.User();
            user.setEmail(createDTO.getEmail());
            user.setPassword(passwordEncoder.encode(createDTO.getPassword()));
            user.setFirstName(createDTO.getName().split(" ")[0]); // Simple split
            user.setLastName(createDTO.getName().contains(" ")
                    ? createDTO.getName().substring(createDTO.getName().indexOf(" ") + 1)
                    : "");
            user.setRole(com.app.pojos.User.Role.USER);
            user.setUserType(com.app.pojos.User.UserType.CUSTOMER);
            userService.saveUser(user);

            // Create Customer entity
            com.app.pojos.Customer customer = new com.app.pojos.Customer();
            customer.setName(createDTO.getName());
            // customer.setEmail(createDTO.getEmail()); // Managed by User entity
            // customer.setPassword(createDTO.getPassword()); // Managed by User entity
            customer.setAddress(createDTO.getAddress());
            customer.setContact(createDTO.getContact());
            customer.setUser(user);

            Employee currentEmployee = getCurrentEmployee();
            if (currentEmployee != null) {
                customer.setEmployee(currentEmployee);
            }

            customerService.saveCustomer(customer);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Customer added successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error adding customer: " + e.getMessage()));
        }
    }

    // EDIT CUSTOMER
    @PutMapping("/editCustomer/{customerId}")
    public ResponseEntity<ApiResponse<String>> updateCustomer(@PathVariable Integer customerId,
            @RequestBody CustomerCreateDTO updateDTO) {
        try {
            com.app.pojos.Customer customer = customerService.findById(customerId);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("Customer not found"));
            }

            customer.setName(updateDTO.getName());
            customer.setAddress(updateDTO.getAddress());
            customer.setContact(updateDTO.getContact());
            // Email/Password update logic usually managed separately or via User entity,
            // skipping for simplicity unless requested

            customerService.saveCustomer(customer);
            return ResponseEntity.ok(ApiResponse.success("Customer updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating customer: " + e.getMessage()));
        }
    }

    // DELETE CUSTOMER
    @DeleteMapping("/deleteCustomer/{customerId}")
    public ResponseEntity<ApiResponse<String>> deleteCustomer(@PathVariable Integer customerId) {
        try {
            com.app.pojos.Customer customer = customerService.findById(customerId);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("Customer not found"));
            }

            // Delete User (Cascade should handle Customer deletion)
            if (customer.getUser() != null) {
                userService.deleteUser(customer.getUser().getEmail());
            } else {
                // Fallback if no user linked (unlikely given schema)
                // customerService.delete(customerId); // Method not exposed in service yet
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Customer has no linked user"));
            }

            return ResponseEntity.ok(ApiResponse.success("Customer deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error deleting customer: " + e.getMessage()));
        }
    }

    // --- SERVICE REQUEST MANAGEMENT ---

    // GET SERVICES BY EMPLOYEE ID (Frontend calls this with currentUser.id)
    @GetMapping("/services/{employeeId}")
    public ResponseEntity<ApiResponse<List<ServiceRequestDTO>>> getServicesByEmployee(
            @PathVariable Integer employeeId) {
        try {
            // Get all customers for this employee
            List<com.app.pojos.Customer> customers = customerService.findByEmployeeId(employeeId);

            // Get all requests for these customers
            List<ServiceRequest> allRequests = new java.util.ArrayList<>();
            for (com.app.pojos.Customer c : customers) {
                List<ServiceRequest> reqs = serviceRequestService.findByCustomerId(c.getId());
                if (reqs != null)
                    allRequests.addAll(reqs);
            }

            List<ServiceRequestDTO> dtos = allRequests.stream()
                    .map(this::convertToServiceRequestDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(dtos));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching services: " + e.getMessage()));
        }
    }

    // GET SERVICE REQUEST BY ID
    @GetMapping("/servicereq/{requestId}")
    public ResponseEntity<ApiResponse<ServiceRequestDTO>> getServiceRequestById(@PathVariable Integer requestId) {
        try {
            ServiceRequest request = serviceRequestService.findById(requestId);
            if (request == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("Request not found"));
            return ResponseEntity.ok(ApiResponse.success(convertToServiceRequestDTO(request)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error: " + e.getMessage()));
        }
    }

    // ADD SERVICE REQUEST (For a customer)
    @PostMapping("/addService/{customerId}")
    public ResponseEntity<ApiResponse<String>> addService(
            @PathVariable Integer customerId,
            @RequestBody ServiceRequestCreateDTO createDTO) {
        try {
            com.app.pojos.Customer customer = customerService.findById(customerId);
            if (customer == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("Customer not found"));

            ServiceRequest req = new ServiceRequest();
            req.setCustomer(customer);
            req.setVehicleRegNo(createDTO.getVehicle_reg_no());
            req.setVehicleType(createDTO.getVehicle_type());
            req.setVehicleBrand(createDTO.getVehicle_brand());
            req.setVehicleModel(createDTO.getVehicle_model());
            req.setDeliveryType(createDTO.getDelivery_type());
            req.setStatus("CREATED");
            req.setServiceDate(java.time.LocalDate.now());

            if (createDTO.getPackage_id() != null) {
                com.app.pojos.ServicePackage pack = servicePackageService.findById(createDTO.getPackage_id());
                req.setServicePackage(pack);
                if (pack != null)
                    req.setTotal(pack.getPackagePrice());
            }

            serviceRequestService.addServiceRequest(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Service created successfully"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error creating service: " + e.getMessage()));
        }
    }

    // UPDATE SERVICE REQUEST
    @PostMapping("/updateService/{requestId}")
    public ResponseEntity<ApiResponse<String>> updateService(
            @PathVariable Integer requestId,
            @RequestBody ServiceRequestCreateDTO updateDTO) {
        try {
            ServiceRequest req = serviceRequestService.findById(requestId);
            if (req == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("Request not found"));

            if (updateDTO.getVehicle_reg_no() != null)
                req.setVehicleRegNo(updateDTO.getVehicle_reg_no());
            if (updateDTO.getVehicle_type() != null)
                req.setVehicleType(updateDTO.getVehicle_type());
            if (updateDTO.getVehicle_brand() != null)
                req.setVehicleBrand(updateDTO.getVehicle_brand());
            if (updateDTO.getVehicle_model() != null)
                req.setVehicleModel(updateDTO.getVehicle_model());
            if (updateDTO.getDelivery_type() != null)
                req.setDeliveryType(updateDTO.getDelivery_type());
            if (updateDTO.getStatus() != null)
                req.setStatus(updateDTO.getStatus());

            if (updateDTO.getPackage_id() != null) {
                com.app.pojos.ServicePackage pack = servicePackageService.findById(updateDTO.getPackage_id());
                req.setServicePackage(pack);
                // Optionally update total, but maybe preserve existing Logic
            }

            if ("COMPLETED".equals(updateDTO.getStatus()) && req.getOutDate() == null) {
                req.setOutDate(java.time.LocalDate.now());
            }

            serviceRequestService.saveServiceRequest(req);
            return ResponseEntity.ok(ApiResponse.success("Service updated successfully"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating service: " + e.getMessage()));
        }
    }

    // CREATE INVOICE (Update status -> INVOICEGENERATED and save financial details)
    @PutMapping("/service/createInvoice/{requestId}")
    public ResponseEntity<ApiResponse<String>> createInvoice(
            @PathVariable Integer requestId,
            @RequestBody InvoiceDTO invoiceDTO) {
        try {
            ServiceRequest req = serviceRequestService.findById(requestId);
            if (req == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("Request not found"));

            req.setStatus("INVOICEGENERATED");

            // Update financial details
            if (invoiceDTO.getProduct_charges() != null)
                req.setProductCharges(invoiceDTO.getProduct_charges());
            if (invoiceDTO.getLabour_charges() != null)
                req.setLabourCharges(invoiceDTO.getLabour_charges());
            if (invoiceDTO.getDiscount() != null)
                req.setDiscount(invoiceDTO.getDiscount());
            if (invoiceDTO.getTotal() != null)
                req.setTotal(invoiceDTO.getTotal());

            // Update dates if provided
            if (invoiceDTO.getService_date() != null)
                req.setServiceDate(invoiceDTO.getService_date());
            if (invoiceDTO.getOut_date() != null)
                req.setOutDate(invoiceDTO.getOut_date());

            serviceRequestService.saveServiceRequest(req);

            return ResponseEntity.ok(ApiResponse.success("Invoice generated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error: " + e.getMessage()));
        }
    }

    // --- OLD ENDPOINTS (retained/adapted) ---

    @GetMapping("/assigned-customers/{employeeId}")
    public ResponseEntity<ApiResponse<List<CustomerDTO>>> getAssignedCustomers(@PathVariable Integer employeeId) {
        // Reuse CustomerService method
        List<com.app.pojos.Customer> customers = customerService.findByEmployeeId(employeeId);
        List<CustomerDTO> dtos = customers.stream().map(this::convertToCustomerDTO).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }

    @GetMapping("/dashboard/{employeeId}")
    public ResponseEntity<ApiResponse<Object>> getEmployeeDashboard(@PathVariable Integer employeeId) {
        // ... existing dashboard logic reuse ...
        try {
            Employee employee = employeeService.findById(employeeId);
            if (employee == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("Employee not found"));

            List<com.app.pojos.Customer> assignedCustomers = customerService.findByEmployeeId(employeeId);
            List<ServiceRequest> allRequests = serviceRequestService.findAll(); // Should filter by assigned in real app
            // Filter allRequests to only those belonging to assigned customers?
            List<ServiceRequest> myRequests = new java.util.ArrayList<>();
            for (com.app.pojos.Customer c : assignedCustomers) {
                List<ServiceRequest> reqs = serviceRequestService.findByCustomerId(c.getId());
                if (reqs != null)
                    myRequests.addAll(reqs);
            }

            long pendingRequests = myRequests.stream()
                    .filter(r -> "PENDING".equals(r.getStatus()) || "CREATED".equals(r.getStatus())).count();
            long completedRequests = myRequests.stream().filter(r -> "COMPLETED".equals(r.getStatus())).count();

            DashboardDTO dashboard = new DashboardDTO();
            dashboard.setEmployee(convertToEmployeeDTO(employee));
            dashboard.setAssignedCustomers(assignedCustomers.size());
            dashboard.setTotalRequests(myRequests.size());
            dashboard.setPendingRequests(pendingRequests);
            dashboard.setCompletedRequests(completedRequests);

            return ResponseEntity.ok(ApiResponse.success(dashboard));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching dashboard: " + e.getMessage()));
        }
    }

    // Helper conversion methods
    private EmployeeDTO convertToEmployeeDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setName(employee.getName());
        dto.setBirthDate(employee.getBirthDate());
        dto.setEmail(employee.getUser() != null ? employee.getUser().getEmail() : null);
        dto.setVendorId(employee.getVendor() != null ? employee.getVendor().getId() : null);
        dto.setVendorName(employee.getVendor() != null ? employee.getVendor().getName() : null);
        return dto;
    }

    private CustomerDTO convertToCustomerDTO(com.app.pojos.Customer customer) {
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

    private ServiceRequestDTO convertToServiceRequestDTO(ServiceRequest request) {
        ServiceRequestDTO dto = new ServiceRequestDTO();
        dto.setRequestId(request.getRequestId());
        dto.setCustomerId(request.getCustomer() != null ? request.getCustomer().getId() : null);
        dto.setVehicleRegNo(request.getVehicleRegNo());
        dto.setVehicleType(request.getVehicleType());
        dto.setVehicleBrand(request.getVehicleBrand());
        dto.setVehicleModel(request.getVehicleModel());
        dto.setDeliveryType(request.getDeliveryType());
        dto.setStatus(request.getStatus());
        dto.setServiceDate(request.getServiceDate());
        dto.setTotal(request.getTotal());
        dto.setPackageId(request.getServicePackage() != null ? request.getServicePackage().getPackageId() : null);
        dto.setOutDate(request.getOutDate());
        dto.setProductCharges(request.getProductCharges());
        dto.setLabourCharges(request.getLabourCharges());
        dto.setDiscount(request.getDiscount());
        return dto;
    }

    // Inner class for dashboard
    private static class DashboardDTO {
        private EmployeeDTO employee;
        private int assignedCustomers;
        private int totalRequests;
        private long pendingRequests;
        private long completedRequests;

        public EmployeeDTO getEmployee() { return employee; }
        public void setEmployee(EmployeeDTO employee) { this.employee = employee; }
        public int getAssignedCustomers() { return assignedCustomers; }
        public void setAssignedCustomers(int assignedCustomers) { this.assignedCustomers = assignedCustomers; }
        public int getTotalRequests() { return totalRequests; }
        public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }
        public long getPendingRequests() { return pendingRequests; }
        public void setPendingRequests(long pendingRequests) { this.pendingRequests = pendingRequests; }
        public long getCompletedRequests() { return completedRequests; }
        public void setCompletedRequests(long completedRequests) { this.completedRequests = completedRequests; }
    }

    static class CustomerCreateDTO {
        private String name;
        private String email;
        private String password;
        private String address;
        private String contact;
        private Integer employee_id;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getContact() { return contact; }
        public void setContact(String contact) { this.contact = contact; }
        public Integer getEmployee_id() { return employee_id; }
        public void setEmployee_id(Integer employee_id) { this.employee_id = employee_id; }
    }

    static class ServiceRequestCreateDTO {
        private String vehicle_reg_no;
        private String vehicle_type;
        private String vehicle_brand;
        private String vehicle_model;
        private String delivery_type;
        private Integer employee_id;
        private Integer customer_Id;
        private String status;
        private Long package_id;

        public String getVehicle_reg_no() { return vehicle_reg_no; }
        public void setVehicle_reg_no(String vehicle_reg_no) { this.vehicle_reg_no = vehicle_reg_no; }
        public String getVehicle_type() { return vehicle_type; }
        public void setVehicle_type(String vehicle_type) { this.vehicle_type = vehicle_type; }
        public String getVehicle_brand() { return vehicle_brand; }
        public void setVehicle_brand(String vehicle_brand) { this.vehicle_brand = vehicle_brand; }
        public String getVehicle_model() { return vehicle_model; }
        public void setVehicle_model(String vehicle_model) { this.vehicle_model = vehicle_model; }
        public String getDelivery_type() { return delivery_type; }
        public void setDelivery_type(String delivery_type) { this.delivery_type = delivery_type; }
        public Integer getEmployee_id() { return employee_id; }
        public void setEmployee_id(Integer employee_id) { this.employee_id = employee_id; }
        public Integer getCustomer_Id() { return customer_Id; }
        public void setCustomer_Id(Integer customer_Id) { this.customer_Id = customer_Id; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Long getPackage_id() { return package_id; }
        public void setPackage_id(Long package_id) { this.package_id = package_id; }
    }

    static class InvoiceDTO {
        private Integer customer_id;
        private Integer request_id;
        private Long package_id;
        private Integer employee_id;
        private java.time.LocalDate service_date;
        private java.time.LocalDate out_date;
        private Double product_charges;
        private Double labour_charges;
        private Double discount;
        private Double total;

        public Integer getCustomer_id() { return customer_id; }
        public void setCustomer_id(Integer customer_id) { this.customer_id = customer_id; }
        public Integer getRequest_id() { return request_id; }
        public void setRequest_id(Integer request_id) { this.request_id = request_id; }
        public Long getPackage_id() { return package_id; }
        public void setPackage_id(Long package_id) { this.package_id = package_id; }
        public Integer getEmployee_id() { return employee_id; }
        public void setEmployee_id(Integer employee_id) { this.employee_id = employee_id; }
        public java.time.LocalDate getService_date() { return service_date; }
        public void setService_date(java.time.LocalDate service_date) { this.service_date = service_date; }
        public java.time.LocalDate getOut_date() { return out_date; }
        public void setOut_date(java.time.LocalDate out_date) { this.out_date = out_date; }
        public Double getProduct_charges() { return product_charges; }
        public void setProduct_charges(Double product_charges) { this.product_charges = product_charges; }
        public Double getLabour_charges() { return labour_charges; }
        public void setLabour_charges(Double labour_charges) { this.labour_charges = labour_charges; }
        public Double getDiscount() { return discount; }
        public void setDiscount(Double discount) { this.discount = discount; }
        public Double getTotal() { return total; }
        public void setTotal(Double total) { this.total = total; }
    }
}