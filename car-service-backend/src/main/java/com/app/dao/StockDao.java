package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.pojos.Stock;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockDao extends JpaRepository<Stock, Integer> {
    
    Optional<Stock> findByItemName(String itemName);
    
    List<Stock> findByQuantityLessThan(Integer quantity);
    
    List<Stock> findByCategory(String category);
}