package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.pojos.Offer;

import java.util.List;

@Repository
public interface OfferDao extends JpaRepository<Offer, Integer> {
    
    List<Offer> findByActiveTrue();
    
    List<Offer> findByOfferDiscountGreaterThan(Double discount);
}