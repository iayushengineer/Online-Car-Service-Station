package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.app.dto.*;
import com.app.pojos.Vendor;
import com.app.service.VendorService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/vendor")
@CrossOrigin(origins = "http://localhost:3000")
@PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
public class VendorController {

    @Autowired
    private VendorService vendorService;

    @GetMapping("/profile/{email}")
    public ResponseEntity<ApiResponse<VendorDTO>> getProfile(@PathVariable String email) {
        try {
            Vendor vendor = vendorService.findByEmail(email);
            if (vendor == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Vendor not found"));
            }
            VendorDTO vendorDTO = convertToVendorDTO(vendor);
            return ResponseEntity.ok(ApiResponse.success(vendorDTO));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching profile: " + e.getMessage()));
        }
    }

    @PutMapping("/profile/{email}")
    public ResponseEntity<ApiResponse<VendorDTO>> updateProfile(
            @PathVariable String email, @RequestBody VendorDTO vendorDetails) {
        try {
            Vendor vendor = vendorService.findByEmail(email);
            if (vendor == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Vendor not found"));
            }

            vendor.setName(vendorDetails.getName());
            vendor.setAddress(vendorDetails.getAddress());
            vendor.setContact(vendorDetails.getContact());

            Vendor updatedVendor = vendorService.saveVendor(vendor);
            VendorDTO updatedDTO = convertToVendorDTO(updatedVendor);

            return ResponseEntity.ok(ApiResponse.success(updatedDTO, "Profile updated successfully"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating profile: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<VendorDTO>> getVendorById(@PathVariable Integer id) {
        try {
            Vendor vendor = vendorService.findById(id);
            if (vendor == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Vendor not found"));
            }
            VendorDTO vendorDTO = convertToVendorDTO(vendor);
            return ResponseEntity.ok(ApiResponse.success(vendorDTO));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching vendor: " + e.getMessage()));
        }
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<VendorDTO>>> getAllVendors() {
        try {
            List<Vendor> vendors = vendorService.findAll();
            List<VendorDTO> vendorDTOs = vendors.stream()
                    .map(this::convertToVendorDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(vendorDTOs));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching vendors: " + e.getMessage()));
        }
    }

    @Autowired
    private com.app.service.EmployeeService employeeService;
    @Autowired
    private com.app.service.CustomerService customerService;
    @Autowired
    private com.app.service.ServiceRequestService serviceRequestService;

    @GetMapping("/services/{vendorId}")
    public ResponseEntity<ApiResponse<List<ServiceRequestDTO>>> getServicesByVendor(@PathVariable Integer vendorId) {
        try {
            // 1. Get Employees
            List<com.app.pojos.Employee> employees = employeeService.getAllByVendorId(vendorId);

            // 2. Get Customers & Services
            List<com.app.pojos.ServiceRequest> allRequests = new java.util.ArrayList<>();

            for (com.app.pojos.Employee emp : employees) {
                List<com.app.pojos.Customer> customers = customerService.findByEmployeeId(emp.getId());
                for (com.app.pojos.Customer cust : customers) {
                    List<com.app.pojos.ServiceRequest> reqs = serviceRequestService.findByCustomerId(cust.getId());
                    if (reqs != null) {
                        allRequests.addAll(reqs);
                    }
                }
            }

            // 3. Convert to DTO
            List<ServiceRequestDTO> dtos = allRequests.stream()
                    .map(this::convertToServiceRequestDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(dtos));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching vendor services: " + e.getMessage()));
        }
    }

    private ServiceRequestDTO convertToServiceRequestDTO(com.app.pojos.ServiceRequest request) {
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

    private VendorDTO convertToVendorDTO(Vendor vendor) {
        VendorDTO dto = new VendorDTO();
        dto.setId(vendor.getId());
        dto.setName(vendor.getName());
        dto.setAddress(vendor.getAddress());
        dto.setContact(vendor.getContact());
        dto.setEmail(vendor.getUser() != null ? vendor.getUser().getEmail() : null);
        dto.setLatitude(vendor.getLatitude());
        dto.setLongitude(vendor.getLongitude());
        return dto;
    }
}