package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dao.ServicePackageDao;
import com.app.pojos.ServicePackage;

import java.util.List;

@Service
@Transactional
public class ServicePackageService implements IServicePackageService {
    
    @Autowired
    private ServicePackageDao servicePackageDao;
    
    @Override
    public ServicePackage saveServicePackage(ServicePackage servicePackage) {
        return servicePackageDao.save(servicePackage);
    }
    
    @Override
    public ServicePackage findById(Long id) {
        return servicePackageDao.findById(id).orElse(null);
    }
    
    @Override
    public List<ServicePackage> findAll() {
        return servicePackageDao.findAll();
    }
    
    @Override
    public List<ServicePackage> findAllActive() {
        return servicePackageDao.findAll().stream()
            .filter(ServicePackage::getActive)
            .toList();
    }
    
    @Override
    public void deleteById(Long id) {
        servicePackageDao.deleteById(id);
    }
}