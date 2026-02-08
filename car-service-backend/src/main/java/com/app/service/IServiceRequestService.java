package com.app.service;

import java.util.List;
import com.app.pojos.ServiceRequest;

public interface IServiceRequestService {
    ServiceRequest addServiceRequest(ServiceRequest serviceRequest);

    ServiceRequest getByRequestId(int requestId);

    ServiceRequest getByCustomerId(int customerId);

    ServiceRequest getByCustomerIdAndStatus(int customerId, String status);

    List<ServiceRequest> getAllServices(int customerId);

    // ADDED
    List<ServiceRequest> findByStatus(String status);

    List<ServiceRequest> findAll();

    void deleteById(Integer id);

    ServiceRequest findById(Integer id);

    List<ServiceRequest> findByCustomerId(Integer customerId);

    ServiceRequest saveServiceRequest(ServiceRequest serviceRequest);
}