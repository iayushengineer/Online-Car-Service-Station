package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.pojos.ServicePackage;

@Repository
public interface ServicePackageDao extends JpaRepository<ServicePackage, Long> {
    
}