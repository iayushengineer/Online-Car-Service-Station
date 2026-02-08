package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dao.AdminDao;
import com.app.pojos.Admin;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AdminService implements IAdminService {

    @Autowired
    AdminDao adminDao;

    public AdminService() {
    }

    @Override
    public Admin findById(int id) {
        Optional<Admin> admin = adminDao.findById(id);
        return admin.orElse(null);
    }

    @Override
    public Admin addAdmin(Admin newAdmin) {
        return adminDao.save(newAdmin);
    }

    @Override
    public Admin getByEmailId(String emailId) {
        Optional<Admin> admin = adminDao.findByEmail(emailId);
        return admin.orElse(null);
    }
    
    // ADDED: Method called by AdminController
    public List<Admin> findAll() {
        return adminDao.findAll();
    }
    
    // ADDED: Method called by AdminController
    public Admin saveAdmin(Admin admin) {
        return adminDao.save(admin);
    }
    
    // ADDED: Method called by AdminController
    public void deleteById(int id) {
        adminDao.deleteById(id);
    }
    
    // ADDED: Alias for getByEmailId (used by AuthController)
    public Admin findByEmail(String email) {
        return getByEmailId(email);
    }

}