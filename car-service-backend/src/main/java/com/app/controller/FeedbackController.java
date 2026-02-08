package com.app.controller;

import com.app.dto.ApiResponse;
import com.app.dto.FeedbackDTO;
import com.app.pojos.Customer;
import com.app.pojos.Feedback;
import com.app.service.CustomerService;
import com.app.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/feedback")
@CrossOrigin(origins = "http://localhost:3000")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;
    @Autowired
    private CustomerService customerService;

    // Add Feedback (Customer only)
    @PostMapping("/add")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<String>> addFeedback(@RequestBody FeedbackDTO feedbackDTO) {
        try {
            Customer customer = customerService.findById(feedbackDTO.getCustomerId());
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Customer not found"));
            }

            Feedback feedback = new Feedback();
            feedback.setCustomer(customer);
            feedback.setFeedbackMessage(feedbackDTO.getFeedbackMessage());
            feedback.setRating(feedbackDTO.getRating());

            feedbackService.addFeedback(feedback);
            return ResponseEntity.ok(ApiResponse.success("Feedback submitted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error submitting feedback: " + e.getMessage()));
        }
    }

    // List All Feedbacks (Admin, Vendor, Employee, Customer)
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDOR', 'EMPLOYEE', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<List<FeedbackDTO>>> getAllFeedbacks() {
        try {
            List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
            List<FeedbackDTO> feedbackDTOs = feedbacks.stream().map(f -> {
                FeedbackDTO dto = new FeedbackDTO();
                dto.setId(f.getId());
                dto.setCustomerId(f.getCustomer().getId());
                dto.setCustomerName(f.getCustomer().getName());
                dto.setFeedbackMessage(f.getFeedbackMessage());
                dto.setRating(f.getRating());
                return dto;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success(feedbackDTOs));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching feedbacks: " + e.getMessage()));
        }
    }
}
