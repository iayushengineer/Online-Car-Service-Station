package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.pojos.Feedback;

import java.util.List;

@Repository
public interface FeedbackDao extends JpaRepository<Feedback, Integer> {
    
    List<Feedback> findByCustomerId(Integer customerId);
    
    List<Feedback> findByRatingGreaterThanEqual(Integer rating);
}