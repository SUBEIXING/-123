package com.hxx.gym.repository;

import com.hxx.gym.entity.NutritionPlanDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NutritionPlanDetailRepository extends JpaRepository<NutritionPlanDetail, Long> {
    // 根据计划ID获取营养计划详情
    List<NutritionPlanDetail> findByPlanId(Long planId);
    
    // 根据计划ID和星期几获取营养计划详情
    List<NutritionPlanDetail> findByPlanIdAndDayOfWeek(Long planId, Integer dayOfWeek);
    
    // 根据计划ID和餐类型获取营养计划详情
    List<NutritionPlanDetail> findByPlanIdAndMealType(Long planId, String mealType);
}