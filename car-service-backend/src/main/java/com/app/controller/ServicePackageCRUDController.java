package com.app.controller;

import com.app.dto.*;
import com.app.pojos.ServicePackage;
import com.app.service.ServicePackageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/servicepackages")
@CrossOrigin(origins = "http://localhost:3000")
public class ServicePackageCRUDController {

    @Autowired
    private ServicePackageService servicePackageService;

    // GET ALL SERVICE PACKAGES
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<ServicePackageDTO>>> getAllServicePackages() {
        try {
            List<ServicePackage> packages = servicePackageService.findAll();
            List<ServicePackageDTO> packageDTOs = packages.stream()
                    .map(this::convertToServicePackageDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(packageDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching service packages: " + e.getMessage()));
        }
    }

    // GET ACTIVE SERVICE PACKAGES (Public)
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<ServicePackageDTO>>> getActiveServicePackages() {
        try {
            List<ServicePackage> packages = servicePackageService.findAllActive();
            List<ServicePackageDTO> packageDTOs = packages.stream()
                    .map(this::convertToServicePackageDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(packageDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching active service packages: " + e.getMessage()));
        }
    }

    // GET SERVICE PACKAGE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServicePackageDTO>> getServicePackageById(@PathVariable Long id) {
        try {
            ServicePackage servicePackage = servicePackageService.findById(id);
            if (servicePackage == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Service package not found with id: " + id));
            }

            ServicePackageDTO packageDTO = convertToServicePackageDTO(servicePackage);
            return ResponseEntity.ok(ApiResponse.success(packageDTO));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching service package: " + e.getMessage()));
        }
    }

    // CREATE NEW SERVICE PACKAGE (Admin/Vendor access)
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDOR')")
    public ResponseEntity<ApiResponse<ServicePackageDTO>> createServicePackage(
            @Valid @RequestBody ServicePackageCreateDTO createDTO) {
        try {
            // Check if package with same name exists
            List<ServicePackage> existingPackages = servicePackageService.findAll();
            boolean nameExists = existingPackages.stream()
                    .anyMatch(p -> p.getPackageName().equalsIgnoreCase(createDTO.getPackageName()));

            if (nameExists) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Service package with this name already exists"));
            }

            ServicePackage servicePackage = new ServicePackage();
            servicePackage.setPackageName(createDTO.getPackageName());
            servicePackage.setPackageDescription(createDTO.getPackageDescription());
            servicePackage.setPackagePrice(createDTO.getPackagePrice());
            servicePackage.setActive(createDTO.getActive() != null ? createDTO.getActive() : true);

            ServicePackage savedPackage = servicePackageService.saveServicePackage(servicePackage);
            ServicePackageDTO packageDTO = convertToServicePackageDTO(savedPackage);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(packageDTO, "Service package created successfully"));
        } catch (Exception e) {
            System.out.println("asdfasdf");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)

                    .body(ApiResponse.error("Error creating service package: " + e.getMessage()));
        }
    }

    // UPDATE SERVICE PACKAGE
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDOR')")
    public ResponseEntity<ApiResponse<ServicePackageDTO>> updateServicePackage(
            @PathVariable Long id,
            @Valid @RequestBody ServicePackageUpdateDTO updateDTO) {
        try {
            ServicePackage servicePackage = servicePackageService.findById(id);
            if (servicePackage == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Service package not found with id: " + id));
            }

            // Check if new name conflicts with other packages
            if (updateDTO.getPackageName() != null &&
                    !servicePackage.getPackageName().equals(updateDTO.getPackageName())) {
                List<ServicePackage> existingPackages = servicePackageService.findAll();
                boolean nameExists = existingPackages.stream()
                        .anyMatch(p -> !p.getPackageId().equals(id) &&
                                p.getPackageName().equalsIgnoreCase(updateDTO.getPackageName()));

                if (nameExists) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(ApiResponse.error("Another service package with this name already exists"));
                }

                servicePackage.setPackageName(updateDTO.getPackageName());
            }

            if (updateDTO.getPackageDescription() != null) {
                servicePackage.setPackageDescription(updateDTO.getPackageDescription());
            }

            if (updateDTO.getPackagePrice() != null) {
                servicePackage.setPackagePrice(updateDTO.getPackagePrice());
            }

            if (updateDTO.getActive() != null) {
                servicePackage.setActive(updateDTO.getActive());
            }

            ServicePackage updatedPackage = servicePackageService.saveServicePackage(servicePackage);
            ServicePackageDTO packageDTO = convertToServicePackageDTO(updatedPackage);

            return ResponseEntity.ok(ApiResponse.success(packageDTO, "Service package updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating service package: " + e.getMessage()));
        }
    }

    // DELETE SERVICE PACKAGE (Soft delete - set inactive)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDOR')")
    public ResponseEntity<ApiResponse<Void>> deleteServicePackage(@PathVariable Long id) {
        try {
            ServicePackage servicePackage = servicePackageService.findById(id);
            if (servicePackage == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Service package not found with id: " + id));
            }

            // Soft delete by setting inactive
            servicePackage.setActive(false);
            servicePackageService.saveServicePackage(servicePackage);

            return ResponseEntity.ok(ApiResponse.success(null, "Service package deactivated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error deleting service package: " + e.getMessage()));
        }
    }

    // SEARCH SERVICE PACKAGES
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ServicePackageDTO>>> searchServicePackages(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Boolean active) {
        try {
            List<ServicePackage> packages = servicePackageService.findAll();

            // Apply filters
            if (name != null && !name.trim().isEmpty()) {
                String searchTerm = name.toLowerCase();
                packages = packages.stream()
                        .filter(p -> p.getPackageName().toLowerCase().contains(searchTerm))
                        .collect(Collectors.toList());
            }

            if (minPrice != null) {
                packages = packages.stream()
                        .filter(p -> p.getPackagePrice() >= minPrice)
                        .collect(Collectors.toList());
            }

            if (maxPrice != null) {
                packages = packages.stream()
                        .filter(p -> p.getPackagePrice() <= maxPrice)
                        .collect(Collectors.toList());
            }

            if (active != null) {
                packages = packages.stream()
                        .filter(p -> p.getActive() == active)
                        .collect(Collectors.toList());
            }

            List<ServicePackageDTO> packageDTOs = packages.stream()
                    .map(this::convertToServicePackageDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(packageDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error searching service packages: " + e.getMessage()));
        }
    }

    // GET PACKAGE STATISTICS
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDOR')")
    public ResponseEntity<ApiResponse<PackageStatsDTO>> getPackageStatistics() {
        try {
            List<ServicePackage> packages = servicePackageService.findAll();

            int totalPackages = packages.size();
            int activePackages = (int) packages.stream().filter(ServicePackage::getActive).count();
            int inactivePackages = totalPackages - activePackages;

            double minPrice = packages.stream()
                    .mapToDouble(ServicePackage::getPackagePrice)
                    .min().orElse(0.0);

            double maxPrice = packages.stream()
                    .mapToDouble(ServicePackage::getPackagePrice)
                    .max().orElse(0.0);

            double averagePrice = packages.stream()
                    .mapToDouble(ServicePackage::getPackagePrice)
                    .average().orElse(0.0);

            PackageStatsDTO stats = new PackageStatsDTO();
            stats.setTotalPackages(totalPackages);
            stats.setActivePackages(activePackages);
            stats.setInactivePackages(inactivePackages);
            stats.setMinPrice(minPrice);
            stats.setMaxPrice(maxPrice);
            stats.setAveragePrice(averagePrice);

            return ResponseEntity.ok(ApiResponse.success(stats));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching package statistics: " + e.getMessage()));
        }
    }

    // Helper method
    private ServicePackageDTO convertToServicePackageDTO(ServicePackage servicePackage) {
        ServicePackageDTO dto = new ServicePackageDTO();
        dto.setPackageId(servicePackage.getPackageId());
        dto.setPackageName(servicePackage.getPackageName());
        dto.setPackageDescription(servicePackage.getPackageDescription());
        dto.setPackagePrice(servicePackage.getPackagePrice());
        dto.setActive(servicePackage.getActive());
        return dto;
    }

    // DTOs
    public static class ServicePackageCreateDTO {
        private String packageName;
        private String packageDescription;
        private Double packagePrice;
        private Boolean active;

        public String getPackageName() { return packageName; }
        public void setPackageName(String packageName) { this.packageName = packageName; }
        public String getPackageDescription() { return packageDescription; }
        public void setPackageDescription(String packageDescription) { this.packageDescription = packageDescription; }
        public Double getPackagePrice() { return packagePrice; }
        public void setPackagePrice(Double packagePrice) { this.packagePrice = packagePrice; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class ServicePackageUpdateDTO {
        private String packageName;
        private String packageDescription;
        private Double packagePrice;
        private Boolean active;

        public String getPackageName() { return packageName; }
        public void setPackageName(String packageName) { this.packageName = packageName; }
        public String getPackageDescription() { return packageDescription; }
        public void setPackageDescription(String packageDescription) { this.packageDescription = packageDescription; }
        public Double getPackagePrice() { return packagePrice; }
        public void setPackagePrice(Double packagePrice) { this.packagePrice = packagePrice; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class PackageStatsDTO {
        private int totalPackages;
        private int activePackages;
        private int inactivePackages;
        private double minPrice;
        private double maxPrice;
        private double averagePrice;

        public int getTotalPackages() { return totalPackages; }
        public void setTotalPackages(int totalPackages) { this.totalPackages = totalPackages; }
        public int getActivePackages() { return activePackages; }
        public void setActivePackages(int activePackages) { this.activePackages = activePackages; }
        public int getInactivePackages() { return inactivePackages; }
        public void setInactivePackages(int inactivePackages) { this.inactivePackages = inactivePackages; }
        public double getMinPrice() { return minPrice; }
        public void setMinPrice(double minPrice) { this.minPrice = minPrice; }
        public double getMaxPrice() { return maxPrice; }
        public void setMaxPrice(double maxPrice) { this.maxPrice = maxPrice; }
        public double getAveragePrice() { return averagePrice; }
        public void setAveragePrice(double averagePrice) { this.averagePrice = averagePrice; }
    }
}