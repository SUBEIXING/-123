package com.hxx.gym.diet.service;

import com.hxx.gym.entity.NutritionPlan;
import java.util.List;

public interface NutritionPlanService {
    NutritionPlan generatePlan(NutritionPlan plan);
    NutritionPlan getLatestPlan(Long userId);
    List<NutritionPlan> getPlanList(Long userId);
    NutritionPlan getPlanById(Long id);
    void updatePlan(NutritionPlan plan);
    void deletePlan(Long id);
}
