package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.app.pojos.Employee;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeDao extends JpaRepository<Employee, Integer> {
	@Query("SELECT e FROM Employee e WHERE e.user.email = :email")
    Optional<Employee> findByEmail(@Param("email") String email);
    
    @Query("SELECT e FROM Employee e WHERE e.vendor.id = :vendorId")
    List<Employee> findAllByVendorId(@Param("vendorId") int vendorId);
}