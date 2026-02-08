package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.app.dto.*;
import com.app.pojos.ServicePackage;
import com.app.service.ServicePackageService;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/servicepackage")
@CrossOrigin(origins = "http://localhost:3000")
public class ServicePackageController {

    @Autowired
    private ServicePackageService servicePackageService;

    @GetMapping("/test")
    public String test() {
        return "ServicePackageController is working! Time: " + Instant.now();
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<ServicePackageDTO>>> getAllServicePackages() {
        try {
            List<ServicePackage> packages = servicePackageService.findAllActive();
            List<ServicePackageDTO> packageDTOs = packages.stream()
                    .map(this::convertToServicePackageDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(packageDTOs));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching service packages: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServicePackageDTO>> getServicePackageById(@PathVariable Long id) {
        try {
            ServicePackage servicePackage = servicePackageService.findById(id);
            if (servicePackage == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Service package not found"));
            }

            ServicePackageDTO packageDTO = convertToServicePackageDTO(servicePackage);
            return ResponseEntity.ok(ApiResponse.success(packageDTO));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching service package: " + e.getMessage()));
        }
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDOR')")
    public ResponseEntity<ApiResponse<ServicePackageDTO>> createServicePackage(
            @RequestBody ServicePackageDTO packageDTO) {
        try {
            ServicePackage servicePackage = convertToServicePackageEntity(packageDTO);
            ServicePackage savedPackage = servicePackageService.saveServicePackage(servicePackage);
            ServicePackageDTO savedDTO = convertToServicePackageDTO(savedPackage);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(savedDTO, "Service package created successfully"));

        } catch (Exception e) {
            System.out.println("without crud");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error creating service package: " + e.getMessage()));
        }
    }

    // Helper conversion methods
    private ServicePackageDTO convertToServicePackageDTO(ServicePackage servicePackage) {
        ServicePackageDTO dto = new ServicePackageDTO();
        dto.setPackageId(servicePackage.getPackageId());
        dto.setPackageName(servicePackage.getPackageName());
        dto.setPackageDescription(servicePackage.getPackageDescription());
        dto.setPackagePrice(servicePackage.getPackagePrice());
        dto.setActive(servicePackage.getActive());
        return dto;
    }

    private ServicePackage convertToServicePackageEntity(ServicePackageDTO dto) {
        ServicePackage servicePackage = new ServicePackage();
        servicePackage.setPackageName(dto.getPackageName());
        servicePackage.setPackageDescription(dto.getPackageDescription());
        servicePackage.setPackagePrice(dto.getPackagePrice());
        servicePackage.setActive(dto.getActive() != null ? dto.getActive() : true);
        return servicePackage;
    }
}