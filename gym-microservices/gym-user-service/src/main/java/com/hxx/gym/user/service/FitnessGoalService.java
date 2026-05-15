package com.hxx.gym.user.service;

import com.hxx.gym.user.entity.FitnessGoal;
import java.util.List;

public interface FitnessGoalService {
    FitnessGoal addFitnessGoal(FitnessGoal fitnessGoal);
    List<FitnessGoal> getFitnessGoalList(Long userId);
    FitnessGoal getLatestFitnessGoal(Long userId);
    void updateFitnessGoal(FitnessGoal fitnessGoal);
    void deleteFitnessGoal(Long id);
}
