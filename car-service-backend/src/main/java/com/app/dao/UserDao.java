package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.pojos.User;

import java.util.Optional;

@Repository
public interface UserDao extends JpaRepository<User, Long> { // Long ID
    Optional<User> findByEmail(String email); // CRITICAL: Add this method
    boolean existsByEmail(String email);
}