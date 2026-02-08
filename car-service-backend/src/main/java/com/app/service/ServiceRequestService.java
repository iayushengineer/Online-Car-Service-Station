package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dao.ServiceRequestDao;
import com.app.pojos.ServiceRequest;

import java.util.List;

@Service
@Transactional
public class ServiceRequestService implements IServiceRequestService {
    
    @Autowired
    private ServiceRequestDao serviceRequestDao;
    
    @Override
    public ServiceRequest addServiceRequest(ServiceRequest serviceRequest) {
        return serviceRequestDao.save(serviceRequest);
    }
    
    @Override
    public ServiceRequest getByRequestId(int requestId) {
        return serviceRequestDao.findById(requestId).orElse(null);
    }
    
    @Override
    public ServiceRequest getByCustomerId(int customerId) {
        List<ServiceRequest> requests = serviceRequestDao.findByCustomerId(customerId);
        return requests.isEmpty() ? null : requests.get(0);
    }
    
    @Override
    public ServiceRequest getByCustomerIdAndStatus(int customerId, String status) {
        List<ServiceRequest> requests = serviceRequestDao.findByCustomerIdAndStatus(customerId, status);
        return requests.isEmpty() ? null : requests.get(0);
    }
    
    @Override
    public List<ServiceRequest> getAllServices(int customerId) {
        return serviceRequestDao.findByCustomerId(customerId);
    }
    
    // ADDED: Method called by controllers
    public List<ServiceRequest> findByStatus(String status) {
        return serviceRequestDao.findByStatus(status);
    }
    
    // ADDED: Method called by controllers
    public List<ServiceRequest> findAll() {
        return serviceRequestDao.findAll();
    }
    
    // ADDED: Method called by controllers
    public void deleteById(Integer id) {
        serviceRequestDao.deleteById(id);
    }
    
    // ADDED: Method called by controllers (alias for getByRequestId)
    public ServiceRequest findById(Integer id) {
        return getByRequestId(id);
    }
    
    // ADDED: Method called by CustomerController
    public List<ServiceRequest> findByCustomerId(Integer customerId) {
        return serviceRequestDao.findByCustomerId(customerId);
    }
    
    // ADDED: Method called by EmployeeController
    public ServiceRequest saveServiceRequest(ServiceRequest serviceRequest) {
        return serviceRequestDao.save(serviceRequest);
    }
}