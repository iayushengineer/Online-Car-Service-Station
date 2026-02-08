package com.app.controller;

import com.app.dto.*;
import com.app.pojos.ServiceRequest;
import com.app.pojos.Customer;
import com.app.pojos.ServicePackage;
import com.app.service.ServiceRequestService;
import com.app.service.CustomerService;
import com.app.service.ServicePackageService;
import com.app.customException.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/servicerequest")
@CrossOrigin(origins = "http://localhost:3000")
public class ServiceRequestController {

    @Autowired
    private ServiceRequestService serviceRequestService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ServicePackageService servicePackageService;

    // GET ALL SERVICE REQUESTS (Admin, Vendor, Employee access)
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDOR', 'EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<ServiceRequestDTO>>> getAllServiceRequests() {
        try {
            List<ServiceRequest> requests = serviceRequestService.findAll();
            List<ServiceRequestDTO> requestDTOs = requests.stream()
                .map(this::convertToServiceRequestDTO)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(requestDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error fetching service requests: " + e.getMessage()));
        }
    }

    // GET SERVICE REQUEST BY ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDOR', 'EMPLOYEE', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<ServiceRequestDTO>> getServiceRequestById(@PathVariable Integer id) {
        try {
            ServiceRequest request = serviceRequestService.findById(id);
            if (request == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Service request not found with id: " + id));
            }
            
            ServiceRequestDTO requestDTO = convertToServiceRequestDTO(request);
            return ResponseEntity.ok(ApiResponse.success(requestDTO));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error fetching service request: " + e.getMessage()));
        }
    }

    // CREATE NEW SERVICE REQUEST (Customer access)
    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<ServiceRequestDTO>> createServiceRequest(
            @Valid @RequestBody ServiceRequestCreateDTO createDTO) {
        try {
            // Validate customer exists
            Customer customer = customerService.findById(createDTO.getCustomerId());
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Customer not found with id: " + createDTO.getCustomerId()));
            }

            // Validate service package exists if provided
            ServicePackage servicePackage = null;
            if (createDTO.getPackageId() != null) {
                servicePackage = servicePackageService.findById(createDTO.getPackageId());
                if (servicePackage == null) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Service package not found with id: " + createDTO.getPackageId()));
                }
            }

            // Create new service request
            ServiceRequest serviceRequest = new ServiceRequest();
            serviceRequest.setCustomer(customer);
            serviceRequest.setServicePackage(servicePackage);
            serviceRequest.setVehicleType(createDTO.getVehicleType());
            serviceRequest.setVehicleModel(createDTO.getVehicleModel());
            serviceRequest.setVehicleBrand(createDTO.getVehicleBrand());
            serviceRequest.setVehicleRegNo(createDTO.getVehicleRegNo());
            serviceRequest.setServiceDate(createDTO.getServiceDate() != null ? 
                createDTO.getServiceDate() : LocalDate.now());
            serviceRequest.setDeliveryType(createDTO.getDeliveryType());
            serviceRequest.setStatus("PENDING");
            
            // Calculate initial total if package is selected
            if (servicePackage != null) {
                serviceRequest.setTotal(servicePackage.getPackagePrice());
            }

            ServiceRequest savedRequest = serviceRequestService.addServiceRequest(serviceRequest);
            ServiceRequestDTO savedDTO = convertToServiceRequestDTO(savedRequest);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(savedDTO, "Service request created successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error creating service request: " + e.getMessage()));
        }
    }

    // UPDATE SERVICE REQUEST STATUS (Employee, Vendor access)
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<ServiceRequestDTO>> updateServiceRequestStatus(
            @PathVariable Integer id,
            @RequestBody ServiceRequestStatusUpdateDTO statusUpdateDTO) {
        try {
            ServiceRequest request = serviceRequestService.findById(id);
            if (request == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Service request not found with id: " + id));
            }

            // Validate status
            String newStatus = statusUpdateDTO.getStatus();
            if (!isValidStatus(newStatus)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid status: " + newStatus));
            }

            // Update status
            request.setStatus(newStatus);
            
            // Set out date if completing service
            if ("COMPLETED".equals(newStatus) && request.getOutDate() == null) {
                request.setOutDate(LocalDate.now());
            }
            
            ServiceRequest updatedRequest = serviceRequestService.saveServiceRequest(request);
            ServiceRequestDTO updatedDTO = convertToServiceRequestDTO(updatedRequest);
            
            return ResponseEntity.ok(ApiResponse.success(updatedDTO, "Service request status updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error updating service request: " + e.getMessage()));
        }
    }

    // UPDATE SERVICE REQUEST DETAILS (Employee, Vendor access)
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<ServiceRequestDTO>> updateServiceRequest(
            @PathVariable Integer id,
            @RequestBody ServiceRequestUpdateDTO updateDTO) {
        try {
            ServiceRequest request = serviceRequestService.findById(id);
            if (request == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Service request not found with id: " + id));
            }

            // Update charges if provided
            if (updateDTO.getLabourCharges() != null) {
                request.setLabourCharges(updateDTO.getLabourCharges());
            }
            if (updateDTO.getDiscount() != null) {
                request.setDiscount(updateDTO.getDiscount());
            }
            if (updateDTO.getProductCharges() != null) {
                request.setProductCharges(updateDTO.getProductCharges());
            }

            // Recalculate total
            double packagePrice = request.getServicePackage() != null ? 
                request.getServicePackage().getPackagePrice() : 0.0;
            double labourCharges = request.getLabourCharges() != null ? 
                request.getLabourCharges() : 0.0;
            double productCharges = request.getProductCharges() != null ? 
                request.getProductCharges() : 0.0;
            double discount = request.getDiscount() != null ? 
                request.getDiscount() : 0.0;
            
            double subtotal = packagePrice + labourCharges + productCharges;
            double total = subtotal - discount;
            request.setTotal(total);

            ServiceRequest updatedRequest = serviceRequestService.saveServiceRequest(request);
            ServiceRequestDTO updatedDTO = convertToServiceRequestDTO(updatedRequest);
            
            return ResponseEntity.ok(ApiResponse.success(updatedDTO, "Service request updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error updating service request: " + e.getMessage()));
        }
    }

    // DELETE SERVICE REQUEST (Admin access only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteServiceRequest(@PathVariable Integer id) {
        try {
            ServiceRequest request = serviceRequestService.findById(id);
            if (request == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Service request not found with id: " + id));
            }

            serviceRequestService.deleteById(id);
            return ResponseEntity.ok(ApiResponse.success(null, "Service request deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error deleting service request: " + e.getMessage()));
        }
    }

    // GET SERVICE REQUESTS BY STATUS (Employee, Vendor, Admin access)
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<ServiceRequestDTO>>> getServiceRequestsByStatus(
            @PathVariable String status) {
        try {
            List<ServiceRequest> requests = serviceRequestService.findByStatus(status);
            List<ServiceRequestDTO> requestDTOs = requests.stream()
                .map(this::convertToServiceRequestDTO)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(requestDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error fetching service requests: " + e.getMessage()));
        }
    }

    // GET SERVICE REQUESTS BY CUSTOMER ID
    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<ServiceRequestDTO>>> getServiceRequestsByCustomer(
            @PathVariable Integer customerId) {
        try {
            // For CUSTOMER role, verify they can only access their own requests
            // This would need additional security checks in a real application
            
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

    // GET DASHBOARD STATISTICS (Admin, Vendor, Employee access)
    @GetMapping("/dashboard/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDOR', 'EMPLOYEE')")
    public ResponseEntity<ApiResponse<DashboardStatsDTO>> getDashboardStatistics() {
        try {
            List<ServiceRequest> allRequests = serviceRequestService.findAll();
            
            long pending = allRequests.stream().filter(r -> "PENDING".equals(r.getStatus())).count();
            long inProgress = allRequests.stream().filter(r -> "IN_PROGRESS".equals(r.getStatus())).count();
            long completed = allRequests.stream().filter(r -> "COMPLETED".equals(r.getStatus())).count();
            long cancelled = allRequests.stream().filter(r -> "CANCELLED".equals(r.getStatus())).count();
            
            double totalRevenue = allRequests.stream()
                .filter(r -> "COMPLETED".equals(r.getStatus()))
                .mapToDouble(r -> r.getTotal() != null ? r.getTotal() : 0.0)
                .sum();
            
            DashboardStatsDTO stats = new DashboardStatsDTO();
            stats.setTotalRequests(allRequests.size());
            stats.setPendingRequests(pending);
            stats.setInProgressRequests(inProgress);
            stats.setCompletedRequests(completed);
            stats.setCancelledRequests(cancelled);
            stats.setTotalRevenue(totalRevenue);
            stats.setAverageRevenue(allRequests.size() > 0 ? totalRevenue / allRequests.size() : 0.0);
            
            return ResponseEntity.ok(ApiResponse.success(stats));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error fetching dashboard statistics: " + e.getMessage()));
        }
    }

    // Helper method to convert ServiceRequest to DTO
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

    // Validate status
    private boolean isValidStatus(String status) {
        return List.of("PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED").contains(status);
    }

    // DTO for creating service request
    public static class ServiceRequestCreateDTO {
        private Integer customerId;
        private Long packageId;
        private String vehicleType;
        private String vehicleModel;
        private String vehicleBrand;
        private String vehicleRegNo;
        private LocalDate serviceDate;
        private String deliveryType;

        public Integer getCustomerId() { return customerId; }
        public void setCustomerId(Integer customerId) { this.customerId = customerId; }
        public Long getPackageId() { return packageId; }
        public void setPackageId(Long packageId) { this.packageId = packageId; }
        public String getVehicleType() { return vehicleType; }
        public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
        public String getVehicleModel() { return vehicleModel; }
        public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }
        public String getVehicleBrand() { return vehicleBrand; }
        public void setVehicleBrand(String vehicleBrand) { this.vehicleBrand = vehicleBrand; }
        public String getVehicleRegNo() { return vehicleRegNo; }
        public void setVehicleRegNo(String vehicleRegNo) { this.vehicleRegNo = vehicleRegNo; }
        public LocalDate getServiceDate() { return serviceDate; }
        public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }
        public String getDeliveryType() { return deliveryType; }
        public void setDeliveryType(String deliveryType) { this.deliveryType = deliveryType; }
    }

    // DTO for updating service request status
    public static class ServiceRequestStatusUpdateDTO {
        private String status;
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    // DTO for updating service request details
    public static class ServiceRequestUpdateDTO {
        private Double labourCharges;
        private Double discount;
        private Double productCharges;
        public Double getLabourCharges() { return labourCharges; }
        public void setLabourCharges(Double labourCharges) { this.labourCharges = labourCharges; }
        public Double getDiscount() { return discount; }
        public void setDiscount(Double discount) { this.discount = discount; }
        public Double getProductCharges() { return productCharges; }
        public void setProductCharges(Double productCharges) { this.productCharges = productCharges; }
    }

    // DTO for dashboard statistics
    public static class DashboardStatsDTO {
        private int totalRequests;
        private long pendingRequests;
        private long inProgressRequests;
        private long completedRequests;
        private long cancelledRequests;
        private double totalRevenue;
        private double averageRevenue;

        public int getTotalRequests() { return totalRequests; }
        public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }
        public long getPendingRequests() { return pendingRequests; }
        public void setPendingRequests(long pendingRequests) { this.pendingRequests = pendingRequests; }
        public long getInProgressRequests() { return inProgressRequests; }
        public void setInProgressRequests(long inProgressRequests) { this.inProgressRequests = inProgressRequests; }
        public long getCompletedRequests() { return completedRequests; }
        public void setCompletedRequests(long completedRequests) { this.completedRequests = completedRequests; }
        public long getCancelledRequests() { return cancelledRequests; }
        public void setCancelledRequests(long cancelledRequests) { this.cancelledRequests = cancelledRequests; }
        public double getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }
        public double getAverageRevenue() { return averageRevenue; }
        public void setAverageRevenue(double averageRevenue) { this.averageRevenue = averageRevenue; }
    }
}