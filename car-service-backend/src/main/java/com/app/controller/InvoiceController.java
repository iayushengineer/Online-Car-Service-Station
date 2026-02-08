package com.app.controller;

import com.app.dto.*;
import com.app.pojos.ServiceRequest;
import com.app.pojos.Customer;
import com.app.pojos.ServicePackage;
import com.app.service.ServiceRequestService;
import com.app.service.CustomerService;
import com.app.service.ServicePackageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/invoice")
@CrossOrigin(origins = "http://localhost:3000")
public class InvoiceController {

    @Autowired private ServiceRequestService serviceRequestService;
    @Autowired private CustomerService customerService;
    @Autowired private ServicePackageService servicePackageService;

    // GENERATE INVOICE FOR SERVICE REQUEST
    @GetMapping("/generate/{requestId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<InvoiceDTO>> generateInvoice(@PathVariable Integer requestId) {
        try {
            ServiceRequest serviceRequest = serviceRequestService.findById(requestId);
            if (serviceRequest == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Service request not found with id: " + requestId));
            }

            // Check if service is completed
            if (!"COMPLETED".equals(serviceRequest.getStatus())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Cannot generate invoice for incomplete service. Status: " + 
                          serviceRequest.getStatus()));
            }

            InvoiceDTO invoice = createInvoiceDTO(serviceRequest);
            return ResponseEntity.ok(ApiResponse.success(invoice, "Invoice generated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error generating invoice: " + e.getMessage()));
        }
    }

    // DOWNLOAD INVOICE AS PDF
    @GetMapping("/download/{requestId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Integer requestId) {
        try {
            ServiceRequest serviceRequest = serviceRequestService.findById(requestId);
            if (serviceRequest == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            // Create PDF content (simplified - in real app use PDF library like iText)
            String pdfContent = generatePDFContent(serviceRequest);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                "invoice_" + requestId + "_" + LocalDate.now() + ".pdf");
            
            return new ResponseEntity<>(pdfContent.getBytes(), headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // GET INVOICE SUMMARY FOR DASHBOARD
    @GetMapping("/summary/{customerId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<InvoiceSummaryDTO>> getInvoiceSummary(
            @PathVariable Integer customerId) {
        try {
            List<ServiceRequest> requests = serviceRequestService.findByCustomerId(customerId);
            
            // Filter completed requests
            List<ServiceRequest> completedRequests = requests.stream()
                .filter(r -> "COMPLETED".equals(r.getStatus()))
                .collect(Collectors.toList());
            
            double totalAmount = completedRequests.stream()
                .mapToDouble(r -> r.getTotal() != null ? r.getTotal() : 0.0)
                .sum();
            
            double totalDiscount = completedRequests.stream()
                .mapToDouble(r -> r.getDiscount() != null ? r.getDiscount() : 0.0)
                .sum();
            
            InvoiceSummaryDTO summary = new InvoiceSummaryDTO();
            summary.setTotalInvoices(completedRequests.size());
            summary.setTotalAmount(totalAmount);
            summary.setTotalDiscount(totalDiscount);
            summary.setNetAmount(totalAmount - totalDiscount);
            summary.setAverageInvoiceAmount(completedRequests.size() > 0 ? 
                totalAmount / completedRequests.size() : 0.0);
            
            return ResponseEntity.ok(ApiResponse.success(summary));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error fetching invoice summary: " + e.getMessage()));
        }
    }

    // GET ALL INVOICES FOR CUSTOMER
    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> getCustomerInvoices(
            @PathVariable Integer customerId) {
        try {
            List<ServiceRequest> requests = serviceRequestService.findByCustomerId(customerId);
            
            // Convert to invoice DTOs
            List<InvoiceDTO> invoices = requests.stream()
                .filter(r -> "COMPLETED".equals(r.getStatus()))
                .map(this::createInvoiceDTO)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success(invoices));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error fetching customer invoices: " + e.getMessage()));
        }
    }

    // SEND INVOICE VIA EMAIL
    @PostMapping("/send/{requestId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> sendInvoiceByEmail(@PathVariable Integer requestId) {
        try {
            ServiceRequest serviceRequest = serviceRequestService.findById(requestId);
            if (serviceRequest == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Service request not found"));
            }

            Customer customer = serviceRequest.getCustomer();
            if (customer == null || customer.getUser() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Customer information missing"));
            }

            String customerEmail = customer.getUser().getEmail();
            // In real application, integrate with email service
            // emailService.sendInvoice(customerEmail, serviceRequest);
            
            return ResponseEntity.ok(ApiResponse.success(null, "Invoice sent to " + customerEmail));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error sending invoice: " + e.getMessage()));
        }
    }

    // Helper method to create Invoice DTO
    private InvoiceDTO createInvoiceDTO(ServiceRequest serviceRequest) {
        InvoiceDTO invoice = new InvoiceDTO();
        invoice.setInvoiceId("INV-" + serviceRequest.getRequestId() + "-" + 
            LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        invoice.setRequestId(serviceRequest.getRequestId());
        invoice.setInvoiceDate(LocalDate.now());
        
        if (serviceRequest.getCustomer() != null) {
            invoice.setCustomerId(serviceRequest.getCustomer().getId());
            invoice.setCustomerName(serviceRequest.getCustomer().getName());
            invoice.setCustomerEmail(serviceRequest.getCustomer().getUser() != null ? 
                serviceRequest.getCustomer().getUser().getEmail() : null);
            invoice.setCustomerContact(serviceRequest.getCustomer().getContact());
            invoice.setCustomerAddress(serviceRequest.getCustomer().getAddress());
        }
        
        invoice.setVehicleType(serviceRequest.getVehicleType());
        invoice.setVehicleModel(serviceRequest.getVehicleModel());
        invoice.setVehicleBrand(serviceRequest.getVehicleBrand());
        invoice.setVehicleRegNo(serviceRequest.getVehicleRegNo());
        invoice.setServiceDate(serviceRequest.getServiceDate());
        invoice.setOutDate(serviceRequest.getOutDate());
        
        // Calculate amounts
        double packagePrice = serviceRequest.getServicePackage() != null ? 
            serviceRequest.getServicePackage().getPackagePrice() : 0.0;
        double labourCharges = serviceRequest.getLabourCharges() != null ? 
            serviceRequest.getLabourCharges() : 0.0;
        double productCharges = serviceRequest.getProductCharges() != null ? 
            serviceRequest.getProductCharges() : 0.0;
        double discount = serviceRequest.getDiscount() != null ? 
            serviceRequest.getDiscount() : 0.0;
        
        double subtotal = packagePrice + labourCharges + productCharges;
        double total = subtotal - discount;
        
        invoice.setPackagePrice(packagePrice);
        invoice.setLabourCharges(labourCharges);
        invoice.setProductCharges(productCharges);
        invoice.setSubtotal(subtotal);
        invoice.setDiscount(discount);
        invoice.setTotal(total);
        invoice.setStatus(serviceRequest.getStatus());
        
        // Add tax calculation (example: 18% GST)
        double taxRate = 0.18;
        double taxAmount = total * taxRate;
        double grandTotal = total + taxAmount;
        
        invoice.setTaxRate(taxRate);
        invoice.setTaxAmount(taxAmount);
        invoice.setGrandTotal(grandTotal);
        
        return invoice;
    }

    // Simplified PDF generation (replace with actual PDF library)
    private String generatePDFContent(ServiceRequest serviceRequest) {
        InvoiceDTO invoice = createInvoiceDTO(serviceRequest);
        
        StringBuilder pdf = new StringBuilder();
        pdf.append("=== CAR SERVICE INVOICE ===\n\n");
        pdf.append("Invoice ID: ").append(invoice.getInvoiceId()).append("\n");
        pdf.append("Date: ").append(invoice.getInvoiceDate()).append("\n\n");
        
        pdf.append("Customer Details:\n");
        pdf.append("Name: ").append(invoice.getCustomerName()).append("\n");
        pdf.append("Email: ").append(invoice.getCustomerEmail()).append("\n");
        pdf.append("Contact: ").append(invoice.getCustomerContact()).append("\n");
        pdf.append("Address: ").append(invoice.getCustomerAddress()).append("\n\n");
        
        pdf.append("Vehicle Details:\n");
        pdf.append("Type: ").append(invoice.getVehicleType()).append("\n");
        pdf.append("Brand: ").append(invoice.getVehicleBrand()).append("\n");
        pdf.append("Model: ").append(invoice.getVehicleModel()).append("\n");
        pdf.append("Registration: ").append(invoice.getVehicleRegNo()).append("\n\n");
        
        pdf.append("Service Details:\n");
        pdf.append("Service Date: ").append(invoice.getServiceDate()).append("\n");
        pdf.append("Delivery Date: ").append(invoice.getOutDate()).append("\n\n");
        
        pdf.append("=== CHARGES ===\n");
        pdf.append(String.format("Package Price:    ₹%.2f\n", invoice.getPackagePrice()));
        pdf.append(String.format("Labour Charges:   ₹%.2f\n", invoice.getLabourCharges()));
        pdf.append(String.format("Product Charges:  ₹%.2f\n", invoice.getProductCharges()));
        pdf.append(String.format("Subtotal:         ₹%.2f\n", invoice.getSubtotal()));
        pdf.append(String.format("Discount:        -₹%.2f\n", invoice.getDiscount()));
        pdf.append(String.format("Total:            ₹%.2f\n", invoice.getTotal()));
        pdf.append(String.format("Tax (%.0f%%):       ₹%.2f\n", invoice.getTaxRate() * 100, invoice.getTaxAmount()));
        pdf.append(String.format("Grand Total:      ₹%.2f\n\n", invoice.getGrandTotal()));
        
        pdf.append("=== TERMS & CONDITIONS ===\n");
        pdf.append("1. Payment due within 30 days\n");
        pdf.append("2. Warranty as per service terms\n");
        pdf.append("3. Contact for any queries\n\n");
        
        pdf.append("Thank you for your business!\n");
        
        return pdf.toString();
    }

    // DTOs
    public static class InvoiceDTO {
        private String invoiceId;
        private Integer requestId;
        private LocalDate invoiceDate;
        private Integer customerId;
        private String customerName;
        private String customerEmail;
        private String customerContact;
        private String customerAddress;
        private String vehicleType;
        private String vehicleModel;
        private String vehicleBrand;
        private String vehicleRegNo;
        private LocalDate serviceDate;
        private LocalDate outDate;
        private Double packagePrice;
        private Double labourCharges;
        private Double productCharges;
        private Double subtotal;
        private Double discount;
        private Double total;
        private String status;
        private Double taxRate;
        private Double taxAmount;
        private Double grandTotal;

        public String getInvoiceId() { return invoiceId; }
        public void setInvoiceId(String invoiceId) { this.invoiceId = invoiceId; }
        public Integer getRequestId() { return requestId; }
        public void setRequestId(Integer requestId) { this.requestId = requestId; }
        public LocalDate getInvoiceDate() { return invoiceDate; }
        public void setInvoiceDate(LocalDate invoiceDate) { this.invoiceDate = invoiceDate; }
        public Integer getCustomerId() { return customerId; }
        public void setCustomerId(Integer customerId) { this.customerId = customerId; }
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getCustomerEmail() { return customerEmail; }
        public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
        public String getCustomerContact() { return customerContact; }
        public void setCustomerContact(String customerContact) { this.customerContact = customerContact; }
        public String getCustomerAddress() { return customerAddress; }
        public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }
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
        public LocalDate getOutDate() { return outDate; }
        public void setOutDate(LocalDate outDate) { this.outDate = outDate; }
        public Double getPackagePrice() { return packagePrice; }
        public void setPackagePrice(Double packagePrice) { this.packagePrice = packagePrice; }
        public Double getLabourCharges() { return labourCharges; }
        public void setLabourCharges(Double labourCharges) { this.labourCharges = labourCharges; }
        public Double getProductCharges() { return productCharges; }
        public void setProductCharges(Double productCharges) { this.productCharges = productCharges; }
        public Double getSubtotal() { return subtotal; }
        public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
        public Double getDiscount() { return discount; }
        public void setDiscount(Double discount) { this.discount = discount; }
        public Double getTotal() { return total; }
        public void setTotal(Double total) { this.total = total; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Double getTaxRate() { return taxRate; }
        public void setTaxRate(Double taxRate) { this.taxRate = taxRate; }
        public Double getTaxAmount() { return taxAmount; }
        public void setTaxAmount(Double taxAmount) { this.taxAmount = taxAmount; }
        public Double getGrandTotal() { return grandTotal; }
        public void setGrandTotal(Double grandTotal) { this.grandTotal = grandTotal; }
    }

    public static class InvoiceSummaryDTO {
        private int totalInvoices;
        private double totalAmount;
        private double totalDiscount;
        private double netAmount;
        private double averageInvoiceAmount;

        public int getTotalInvoices() { return totalInvoices; }
        public void setTotalInvoices(int totalInvoices) { this.totalInvoices = totalInvoices; }
        public double getTotalAmount() { return totalAmount; }
        public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
        public double getTotalDiscount() { return totalDiscount; }
        public void setTotalDiscount(double totalDiscount) { this.totalDiscount = totalDiscount; }
        public double getNetAmount() { return netAmount; }
        public void setNetAmount(double netAmount) { this.netAmount = netAmount; }
        public double getAverageInvoiceAmount() { return averageInvoiceAmount; }
        public void setAverageInvoiceAmount(double averageInvoiceAmount) { this.averageInvoiceAmount = averageInvoiceAmount; }
    }
}