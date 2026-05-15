package com.hxx.gym.diet.service.impl;

import com.hxx.gym.diet.mapper.NutritionPlanMapper;
import com.hxx.gym.diet.service.NutritionPlanService;
import com.hxx.gym.entity.NutritionPlan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class NutritionPlanServiceImpl implements NutritionPlanService {

    @Autowired
    private NutritionPlanMapper nutritionPlanMapper;

    @Override
    public NutritionPlan generatePlan(NutritionPlan plan) {
        plan.setCreateTime(new Date());
        plan.setUpdateTime(new Date());
        nutritionPlanMapper.insert(plan);
        return plan;
    }

    @Override
    public NutritionPlan getLatestPlan(Long userId) {
        List<NutritionPlan> plans = nutritionPlanMapper.findByUserIdOrderByCreateTimeDesc(userId);
        NutritionPlan plan = plans.isEmpty() ? null : plans.get(0);
        if (plan == null) {
            plan = new NutritionPlan();
            plan.setUserId(userId);
            plan.setPlanName("默认营养计划");
            plan.setDailyCalories(2000);
            plan.setProteinIntake(150.0);
            plan.setCarbohydrateIntake(250.0);
            plan.setFatIntake(60.0);
            plan.setCreateTime(new Date());
            plan.setUpdateTime(new Date());
            nutritionPlanMapper.insert(plan);
        }
        return plan;
    }

    @Override
    public List<NutritionPlan> getPlanList(Long userId) {
        return nutritionPlanMapper.findByUserIdOrderByCreateTimeDesc(userId);
    }

    @Override
    public NutritionPlan getPlanById(Long id) {
        return nutritionPlanMapper.selectById(id);
    }

    @Override
    public void updatePlan(NutritionPlan plan) {
        plan.setUpdateTime(new Date());
        nutritionPlanMapper.updateById(plan);
    }

    @Override
    public void deletePlan(Long id) {
        nutritionPlanMapper.deleteById(id);
    }
}
