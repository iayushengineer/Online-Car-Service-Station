package com.app.service;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.app.pojos.User;

public interface IUserService extends UserDetailsService {
    User addUser(User user);
    User findByEmail(String userEmail);
    User deactivateUser(String userEmail);
    User activateUser(String userEmail);
    void deleteUser(String userEmail);
}