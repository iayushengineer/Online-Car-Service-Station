package com.app.service;

import com.app.pojos.Feedback;
import java.util.List;

public interface FeedbackService {
    Feedback addFeedback(Feedback feedback);

    List<Feedback> getAllFeedbacks();

    List<Feedback> getFeedbackByCustomerId(Integer customerId);
}
