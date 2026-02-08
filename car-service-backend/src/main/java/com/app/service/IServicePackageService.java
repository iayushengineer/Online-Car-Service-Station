package com.app.service;

import java.util.List;

import com.app.pojos.ServicePackage;

public interface IServicePackageService {
    ServicePackage saveServicePackage(ServicePackage servicePackage);
    ServicePackage findById(Long id);
    List<ServicePackage> findAll();
    List<ServicePackage> findAllActive();
    void deleteById(Long id);
}