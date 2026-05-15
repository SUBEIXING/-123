package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.TrainingPlan;
import java.util.List;

public interface TrainingPlanService {
    void addPlan(TrainingPlan plan);
    List<TrainingPlan> getPlansByUser(Long userId);
    TrainingPlan getPlanById(Long id);
    TrainingPlan getCurrentPlan(Long userId);
    int calculateCurrentDay(TrainingPlan plan);
    void updatePlan(TrainingPlan plan);
    void deletePlan(Long id);
    List<TrainingPlan> searchPlans(Long userId, String keyword);
    List<TrainingPlan> getPlansByTrainer(Long trainerId);
    List<TrainingPlan> searchPlansByTrainer(Long trainerId, String keyword);
}
