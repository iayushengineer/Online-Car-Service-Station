package com.app.controller;

import com.app.dto.*;
import com.app.pojos.Customer;
import com.app.pojos.ServiceRequest;
import com.app.service.CustomerService;
import com.app.service.ServiceRequestService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/customer")
@CrossOrigin(origins = "http://localhost:3000")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private ServiceRequestService serviceRequestService;

    @GetMapping("/profile/{email}")
    public ResponseEntity<ApiResponse<CustomerDTO>> getProfile(@PathVariable String email) {
        try {
            Customer customer = customerService.findByEmail(email);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Customer not found"));
            }

            CustomerDTO customerDTO = convertToCustomerDTO(customer);
            return ResponseEntity.ok(ApiResponse.success(customerDTO));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching profile: " + e.getMessage()));
        }
    }

    @PutMapping("/profile/{email}")
    public ResponseEntity<ApiResponse<CustomerDTO>> updateProfile(
            @PathVariable String email, @RequestBody CustomerDTO customerDetails) {
        try {
            Customer customer = customerService.findByEmail(email);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Customer not found"));
            }

            customer.setName(customerDetails.getName());
            customer.setBirthDate(customerDetails.getBirthDate());
            customer.setContact(customerDetails.getContact());
            customer.setAddress(customerDetails.getAddress());

            Customer updatedCustomer = customerService.saveCustomer(customer);
            CustomerDTO updatedDTO = convertToCustomerDTO(updatedCustomer);

            return ResponseEntity.ok(ApiResponse.success(updatedDTO, "Profile updated successfully"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating profile: " + e.getMessage()));
        }
    }

    @GetMapping("/service-requests/{customerId}")
    public ResponseEntity<ApiResponse<List<ServiceRequestDTO>>> getServiceRequests(
            @PathVariable Integer customerId) {
        try {
            List<ServiceRequest> requests = serviceRequestService.findByCustomerId(customerId);
            List<ServiceRequestDTO> requestDTOs = requests.stream()
                    .map(this::convertToServiceRequestDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(requestDTOs));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching service requests: " + e.getMessage()));
        }
    }

    @GetMapping("/service-request/{requestId}")
    public ResponseEntity<ApiResponse<ServiceRequestDTO>> getServiceRequestById(@PathVariable Integer requestId) {
        try {
            ServiceRequest request = serviceRequestService.findById(requestId);
            if (request == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Request not found"));
            }
            return ResponseEntity.ok(ApiResponse.success(convertToServiceRequestDTO(request)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching service request: " + e.getMessage()));
        }
    }

    @GetMapping("/details/{customerId}")
    public ResponseEntity<ApiResponse<CustomerDTO>> getCustomerById(@PathVariable Integer customerId) {
        try {
            Customer customer = customerService.findById(customerId);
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

    @GetMapping("/dashboard/{customerId}")
    public ResponseEntity<ApiResponse<Object>> getCustomerDashboard(@PathVariable Integer customerId) {
        try {
            Customer customer = customerService.findById(customerId);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Customer not found"));
            }

            List<ServiceRequest> requests = serviceRequestService.findByCustomerId(customerId);
            long pendingRequests = requests.stream().filter(r -> "PENDING".equals(r.getStatus())).count();
            long completedRequests = requests.stream().filter(r -> "COMPLETED".equals(r.getStatus())).count();

            DashboardDTO dashboard = new DashboardDTO();
            dashboard.setCustomer(convertToCustomerDTO(customer));
            dashboard.setTotalRequests(requests.size());
            dashboard.setPendingRequests(pendingRequests);
            dashboard.setCompletedRequests(completedRequests);

            return ResponseEntity.ok(ApiResponse.success(dashboard));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching dashboard: " + e.getMessage()));
        }
    }

    // Helper conversion methods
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

    private ServiceRequestDTO convertToServiceRequestDTO(ServiceRequest request) {
        ServiceRequestDTO dto = new ServiceRequestDTO();
        dto.setRequestId(request.getRequestId());
        dto.setCustomerId(request.getCustomer() != null ? request.getCustomer().getId() : null);
        dto.setPackageId(request.getServicePackage() != null ? request.getServicePackage().getPackageId() : null);
        dto.setVehicleType(request.getVehicleType());
        dto.setVehicleModel(request.getVehicleModel());
        dto.setVehicleBrand(request.getVehicleBrand());
        dto.setVehicleRegNo(request.getVehicleRegNo());
        dto.setServiceDate(request.getServiceDate());
        dto.setOutDate(request.getOutDate());
        dto.setDeliveryType(request.getDeliveryType());
        dto.setStatus(request.getStatus());
        dto.setLabourCharges(request.getLabourCharges());
        dto.setDiscount(request.getDiscount());
        dto.setProductCharges(request.getProductCharges());
        dto.setTotal(request.getTotal());
        return dto;
    }

    // Inner class for dashboard
    private static class DashboardDTO {
        private CustomerDTO customer;
        private int totalRequests;
        private long pendingRequests;
        private long completedRequests;

        public CustomerDTO getCustomer() { return customer; }
        public void setCustomer(CustomerDTO customer) { this.customer = customer; }
        public int getTotalRequests() { return totalRequests; }
        public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }
        public long getPendingRequests() { return pendingRequests; }
        public void setPendingRequests(long pendingRequests) { this.pendingRequests = pendingRequests; }
        public long getCompletedRequests() { return completedRequests; }
        public void setCompletedRequests(long completedRequests) { this.completedRequests = completedRequests; }
    }
}