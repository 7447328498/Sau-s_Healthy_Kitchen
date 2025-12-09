package com.ecom.service;

import java.util.List;
import com.ecom.model.Feedback;

public interface FeedbackService {
    Feedback saveFeedback(Feedback feedback);
    List<Feedback> getAllFeedbacks();
    boolean deleteFeedbackById(Integer id);
    boolean deleteFeedbackById(Long id);
}
