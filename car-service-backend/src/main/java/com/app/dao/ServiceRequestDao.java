package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.pojos.ServiceRequest;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRequestDao extends JpaRepository<ServiceRequest, Integer> {
    List<ServiceRequest> findByCustomerId(Integer customerId);
    List<ServiceRequest> findByCustomerIdAndStatus(Integer customerId, String status);
    List<ServiceRequest> findByStatus(String status);
}