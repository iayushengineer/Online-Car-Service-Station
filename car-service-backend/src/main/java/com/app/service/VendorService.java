package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.customException.RecordNotFoundException;
import com.app.dao.VendorDao;
import com.app.pojos.Vendor;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class VendorService implements IVendorService {

    @Autowired
    private VendorDao vendorDao;

    public VendorService() {
    }

    @Override
    public Vendor findById(int id) {
        Optional<Vendor> vendor = vendorDao.findById(id);
        return vendor.orElse(null);
    }

    @Override
    public Vendor addVendor(Vendor newVendor) {
        return vendorDao.save(newVendor);
    }

    @Override
    public void deleteVendor(int id) {
        if (vendorDao.existsById(id)) {
            vendorDao.deleteById(id);
        } else {
            throw new RecordNotFoundException("Vendor not found with id: " + id);
        }
    }

    @Override
    public Vendor getByEmailId(String email) {
        Optional<Vendor> vendor = vendorDao.findByEmail(email);
        return vendor.orElse(null);
    }
    
    // ADDED: Method called by VendorController
    public List<Vendor> findAll() {
        return vendorDao.findAll();
    }
    
    // ADDED: Method called by VendorController
    public Vendor saveVendor(Vendor vendor) {
        return vendorDao.save(vendor);
    }
    
    // ADDED: Alias for getByEmailId (used by AuthController & VendorController)
    public Vendor findByEmail(String email) {
        return getByEmailId(email);
    }
}