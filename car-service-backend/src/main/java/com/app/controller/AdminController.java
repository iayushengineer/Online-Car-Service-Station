package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.app.pojos.Admin;
import com.app.service.AdminService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/list")
    public ResponseEntity<?> getAllAdmins() {
        try {
            List<Admin> admins = adminService.findAll();
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("data", admins);
            response.put("count", admins.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Error fetching admins: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAdminById(@PathVariable Integer id) {
        try {
            Admin admin = adminService.findById(id);
            if (admin == null) {
                Map<String, String> error = new HashMap<>();
                error.put("status", "error");
                error.put("message", "Admin not found with id: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            return ResponseEntity.ok(admin);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Error fetching admin: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/profile/{email}")
    public ResponseEntity<?> getAdminByEmail(@PathVariable String email) {
        try {
            Admin admin = adminService.findByEmail(email);
            if (admin == null) {
                Map<String, String> error = new HashMap<>();
                error.put("status", "error");
                error.put("message", "Admin not found with email: " + email);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            return ResponseEntity.ok(admin);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Error fetching admin: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createAdmin(@RequestBody Admin admin) {
        try {
            Admin savedAdmin = adminService.saveAdmin(admin);
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Admin created successfully");
            response.put("data", savedAdmin);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Error creating admin: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAdmin(@PathVariable Integer id, @RequestBody Admin admin) {
        try {
            Admin existingAdmin = adminService.findById(id);
            if (existingAdmin == null) {
                Map<String, String> error = new HashMap<>();
                error.put("status", "error");
                error.put("message", "Admin not found with id: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            admin.setId(id);
            Admin updatedAdmin = adminService.saveAdmin(admin);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Admin updated successfully");
            response.put("data", updatedAdmin);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Error updating admin: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAdmin(@PathVariable Integer id) {
        try {
            Admin admin = adminService.findById(id);
            if (admin == null) {
                Map<String, String> error = new HashMap<>();
                error.put("status", "error");
                error.put("message", "Admin not found with id: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            adminService.deleteById(id);

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Admin deleted successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Error deleting admin: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @Autowired
    private com.app.service.VendorService vendorService;
    @Autowired
    private com.app.service.UserService userService;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @PostMapping("/vendor/signup")
    public ResponseEntity<?> registerVendor(
            @RequestBody com.app.controller.EmployeeManagementController.EmployeeCreateDTO signupRequest) {
        try {
            if (userService.existsByEmail(signupRequest.getEmail())) {
                Map<String, String> error = new HashMap<>();
                error.put("status", "error");
                error.put("message", "Email is already in use!");
                return ResponseEntity.badRequest().body(error);
            }

            // Create User
            com.app.pojos.User user = new com.app.pojos.User();
            user.setEmail(signupRequest.getEmail());
            user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
            user.setFirstName(signupRequest.getName()); // Use name as firstname
            user.setLastName("");
            user.setUserType(com.app.pojos.User.UserType.VENDOR);
            user.setRole(com.app.pojos.User.Role.VENDOR);
            user.setActive(1);

            com.app.pojos.User savedUser = userService.saveUser(user);

            // Create Vendor
            com.app.pojos.Vendor vendor = new com.app.pojos.Vendor();
            vendor.setName(signupRequest.getName());
            // vendor.setEmail(signupRequest.getEmail()); // Email is in User entity
            vendor.setContact(signupRequest.getContact());
            vendor.setAddress(signupRequest.getAddress());
            vendor.setUser(savedUser);

            vendorService.saveVendor(vendor);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Vendor registered successfully!");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Error registering vendor: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalAdmins", adminService.findAll().size());
            stats.put("timestamp", java.time.LocalDateTime.now().toString());

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("data", stats);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Error fetching dashboard stats: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}