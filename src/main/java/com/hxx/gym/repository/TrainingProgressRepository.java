package com.hxx.gym.repository;

import com.hxx.gym.entity.TrainingProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingProgressRepository extends JpaRepository<TrainingProgress, Long> {
    // 根据用户ID和计划ID获取训练进度
    TrainingProgress findByUserIdAndPlanId(Long userId, Long planId);
    
    // 根据用户ID获取所有训练进度
    List<TrainingProgress> findByUserId(Long userId);
    
    // 根据计划ID获取训练进度
    List<TrainingProgress> findByPlanId(Long planId);
}