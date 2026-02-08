package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.app.pojos.Vendor;

import java.util.Optional;

@Repository
public interface VendorDao extends JpaRepository<Vendor, Integer> {
	@Query("SELECT v FROM Vendor v WHERE v.user.email = :email")
    Optional<Vendor> findByEmail(@Param("email") String email);
}