package com.app.controller;

import com.app.dto.ApiResponse;
import com.app.dto.VendorDTO;
import com.app.pojos.Vendor;
import com.app.service.VendorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/home")
public class HomeController {

    @Autowired
    private VendorService vendorService;

    @GetMapping("/status")
    public Map<String, String> getStatus() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Car Service API is running");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return response;
    }

    @GetMapping("/info")
    public Map<String, Object> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("app", "Car Service Management System");
        info.put("version", "1.0.0");
        info.put("description", "Multi-role car service station management system");
        info.put("author", "Your Name");
        info.put("contact", "your.email@example.com");
        return info;
    }

    /**
     * Public endpoint for map: returns all vendors with id, name, address, contact, latitude, longitude.
     * Used to show vendor locations as pins on Google Maps (no auth required).
     */
    @GetMapping("/vendors/map")
    public ResponseEntity<ApiResponse<List<VendorDTO>>> getVendorsForMap() {
        List<Vendor> vendors = vendorService.findAll();
        List<VendorDTO> dtos = vendors.stream()
                .map(this::toMapDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }

    private VendorDTO toMapDTO(Vendor v) {
        VendorDTO dto = new VendorDTO();
        dto.setId(v.getId());
        dto.setName(v.getName());
        dto.setAddress(v.getAddress());
        dto.setContact(v.getContact());
        dto.setLatitude(v.getLatitude());
        dto.setLongitude(v.getLongitude());
        return dto;
    }
}