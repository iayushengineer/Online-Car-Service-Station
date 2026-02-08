package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.app.pojos.Admin;

import java.util.Optional;

@Repository
public interface AdminDao extends JpaRepository<Admin, Integer> {
	 @Query("SELECT a FROM Admin a WHERE a.user.email = :email")
	    Optional<Admin> findByEmail(@Param("email") String email);
}