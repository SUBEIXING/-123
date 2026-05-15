package com.hxx.gym.repository;

import com.hxx.gym.entity.NutritionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NutritionPlanRepository extends JpaRepository<NutritionPlan, Long> {
    // 根据用户ID获取营养计划列表
    List<NutritionPlan> findByUserIdOrderByCreateTimeDesc(Long userId);
    
    // 根据用户ID和状态获取营养计划
    List<NutritionPlan> findByUserIdAndStatusOrderByCreateTimeDesc(Long userId, String status);
    
    // 根据计划ID获取营养计划
    NutritionPlan findByIdAndUserId(Long id, Long userId);
}