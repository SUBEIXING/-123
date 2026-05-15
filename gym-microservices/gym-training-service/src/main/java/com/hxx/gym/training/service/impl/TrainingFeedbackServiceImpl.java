package com.hxx.gym.training.service.impl;

import com.hxx.gym.training.entity.TrainingFeedback;
import com.hxx.gym.training.mapper.TrainingFeedbackMapper;
import com.hxx.gym.training.service.TrainingFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TrainingFeedbackServiceImpl implements TrainingFeedbackService {

    @Autowired
    private TrainingFeedbackMapper trainingFeedbackMapper;

    @Override
    public void addFeedback(TrainingFeedback feedback) {
        Date now = new Date();
        feedback.setFeedbackDate(now);
        feedback.setCreateTime(now);
        feedback.setUpdateTime(now);
        trainingFeedbackMapper.insert(feedback);
    }

    @Override
    public List<TrainingFeedback> getFeedbacksByUser(Long userId) {
        return trainingFeedbackMapper.findByUserId(userId);
    }

    @Override
    public List<TrainingFeedback> getFeedbacksByPlan(Long planId) {
        return trainingFeedbackMapper.findByPlanId(planId);
    }

    @Override
    public TrainingFeedback getFeedbackById(Long id) {
        return trainingFeedbackMapper.selectById(id);
    }

    @Override
    public void updateFeedback(TrainingFeedback feedback) {
        feedback.setUpdateTime(new Date());
        trainingFeedbackMapper.updateById(feedback);
    }

    @Override
    public void deleteFeedback(Long id) {
        trainingFeedbackMapper.deleteById(id);
    }
}