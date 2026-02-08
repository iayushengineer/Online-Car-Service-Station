package com.app.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.pojos.Question;

import java.util.List;

@Repository
public interface QuestionDao extends JpaRepository<Question, Integer> {
    
    List<Question> findByActiveTrue();
    
    List<Question> findByCategory(String category);
}