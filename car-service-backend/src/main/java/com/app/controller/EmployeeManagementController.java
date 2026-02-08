package com.app.controller;

import com.app.dto.*;
import com.app.pojos.Employee;
import com.app.pojos.Vendor;
import com.app.pojos.User;
import com.app.service.EmployeeService;
import com.app.service.VendorService;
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
@RequestMapping("/employees")
@CrossOrigin(origins = "http://localhost:3000")
public class EmployeeManagementController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private VendorService vendorService;
    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    // GET ALL EMPLOYEES FOR A VENDOR
    @GetMapping("/vendor/{vendorId}")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> getEmployeesByVendor(
            @PathVariable Integer vendorId) {
        try {
            List<Employee> employees = employeeService.getAllByVendorId(vendorId);
            List<EmployeeDTO> employeeDTOs = employees.stream()
                    .map(this::convertToEmployeeDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(employeeDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching employees: " + e.getMessage()));
        }
    }

    // CREATE NEW EMPLOYEE (Vendor creates employee)
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeDTO>> createEmployee(
            @Valid @RequestBody EmployeeCreateDTO createDTO) {
        try {
            // Validate vendor exists
            Vendor vendor = vendorService.findById(createDTO.getVendorId());
            if (vendor == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Vendor not found with id: " + createDTO.getVendorId()));
            }

            // Check if email already exists
            if (userService.existsByEmail(createDTO.getEmail())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Email already exists: " + createDTO.getEmail()));
            }

            // Create user account for employee
            User user = new User();
            user.setEmail(createDTO.getEmail());
            user.setPassword(passwordEncoder.encode(createDTO.getPassword()));
            user.setFirstName(createDTO.getFirstName());
            user.setLastName(createDTO.getLastName());
            user.setUserType(User.UserType.EMPLOYEE);
            user.setRole(User.Role.EMPLOYEE);
            user.setActive(1);

            User savedUser = userService.saveUser(user);

            // Create employee profile
            Employee employee = new Employee();
            employee.setUser(savedUser);
            employee.setName(createDTO.getName());
            employee.setBirthDate(createDTO.getBirthDate());
            employee.setContact(createDTO.getContact());
            employee.setAddress(createDTO.getAddress());
            employee.setVendor(vendor);

            Employee savedEmployee = employeeService.addEmployee(employee);
            EmployeeDTO employeeDTO = convertToEmployeeDTO(savedEmployee);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(employeeDTO, "Employee created successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error creating employee: " + e.getMessage()));
        }
    }

    // UPDATE EMPLOYEE PROFILE
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeDTO>> updateEmployee(
            @PathVariable Integer id,
            @Valid @RequestBody EmployeeUpdateDTO updateDTO) {
        try {
            Employee employee = employeeService.findById(id);
            if (employee == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Employee not found with id: " + id));
            }

            // Update employee details
            employee.setName(updateDTO.getName());
            employee.setBirthDate(updateDTO.getBirthDate());
            employee.setContact(updateDTO.getContact());
            employee.setAddress(updateDTO.getAddress());

            // Update vendor if changed
            if (updateDTO.getVendorId() != null &&
                    (employee.getVendor() == null || !employee.getVendor().getId().equals(updateDTO.getVendorId()))) {
                Vendor vendor = vendorService.findById(updateDTO.getVendorId());
                if (vendor != null) {
                    employee.setVendor(vendor);
                }
            }

            Employee updatedEmployee = employeeService.saveEmployee(employee);
            EmployeeDTO employeeDTO = convertToEmployeeDTO(updatedEmployee);

            return ResponseEntity.ok(ApiResponse.success(employeeDTO, "Employee updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating employee: " + e.getMessage()));
        }
    }

    // DELETE EMPLOYEE
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Integer id) {
        try {
            Employee employee = employeeService.findById(id);
            if (employee == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Employee not found with id: " + id));
            }

            // Deactivate user account
            if (employee.getUser() != null) {
                userService.deactivateUser(employee.getUser().getEmail());
            }

            return ResponseEntity.ok(ApiResponse.success(null, "Employee deactivated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error deleting employee: " + e.getMessage()));
        }
    }

    // GET EMPLOYEE DETAILS
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN', 'EMPLOYEE')")
    public ResponseEntity<ApiResponse<EmployeeDTO>> getEmployeeById(@PathVariable Integer id) {
        try {
            Employee employee = employeeService.findById(id);
            if (employee == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Employee not found with id: " + id));
            }

            EmployeeDTO employeeDTO = convertToEmployeeDTO(employee);
            return ResponseEntity.ok(ApiResponse.success(employeeDTO));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching employee: " + e.getMessage()));
        }
    }

    // SEARCH EMPLOYEES
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> searchEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer vendorId) {
        try {
            List<Employee> allEmployees;

            if (vendorId != null) {
                allEmployees = employeeService.getAllByVendorId(vendorId);
            } else {
                // Get all employees (might need pagination for large datasets)
                allEmployees = employeeService.findAll();
            }

            // Filter by name if provided
            if (name != null && !name.trim().isEmpty()) {
                String searchTerm = name.toLowerCase();
                allEmployees = allEmployees.stream()
                        .filter(e -> e.getName().toLowerCase().contains(searchTerm))
                        .collect(Collectors.toList());
            }

            List<EmployeeDTO> employeeDTOs = allEmployees.stream()
                    .map(this::convertToEmployeeDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(employeeDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error searching employees: " + e.getMessage()));
        }
    }

    // Helper method
    private EmployeeDTO convertToEmployeeDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setName(employee.getName());
        dto.setBirthDate(employee.getBirthDate());
        dto.setEmail(employee.getUser() != null ? employee.getUser().getEmail() : null);
        dto.setVendorId(employee.getVendor() != null ? employee.getVendor().getId() : null);
        dto.setVendorName(employee.getVendor() != null ? employee.getVendor().getName() : null);
        dto.setContact(employee.getContact());
        dto.setAddress(employee.getAddress());
        return dto;
    }

    // DTO for creating employee
    public static class EmployeeCreateDTO {
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String name;
        private LocalDate birthDate;
        private String contact;
        private String address;
        private Integer vendorId;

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
        public Integer getVendorId() { return vendorId; }
        public void setVendorId(Integer vendorId) { this.vendorId = vendorId; }
    }

    // DTO for updating employee
    public static class EmployeeUpdateDTO {
        private String name;
        private LocalDate birthDate;
        private String contact;
        private String address;
        private Integer vendorId;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public LocalDate getBirthDate() { return birthDate; }
        public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
        public String getContact() { return contact; }
        public void setContact(String contact) { this.contact = contact; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public Integer getVendorId() { return vendorId; }
        public void setVendorId(Integer vendorId) { this.vendorId = vendorId; }
    }
}