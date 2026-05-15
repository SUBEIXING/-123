package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.TrainingFeedback;

import java.util.List;

public interface TrainingFeedbackService {
    void addFeedback(TrainingFeedback feedback);
    List<TrainingFeedback> getFeedbacksByUser(Long userId);
    List<TrainingFeedback> getFeedbacksByPlan(Long planId);
    TrainingFeedback getFeedbackById(Long id);
    void updateFeedback(TrainingFeedback feedback);
    void deleteFeedback(Long id);
}