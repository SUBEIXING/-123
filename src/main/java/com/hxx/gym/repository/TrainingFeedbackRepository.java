package com.hxx.gym.repository;

import com.hxx.gym.entity.TrainingFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingFeedbackRepository extends JpaRepository<TrainingFeedback, Long> {
    // 根据用户ID获取反馈列表
    List<TrainingFeedback> findByUserIdOrderByFeedbackDateDesc(Long userId);
    
    // 根据计划ID获取反馈列表
    List<TrainingFeedback> findByPlanIdOrderByFeedbackDateDesc(Long planId);
    
    // 根据记录ID获取反馈
    TrainingFeedback findByRecordId(Long recordId);
    
    // 根据用户ID和计划ID获取反馈列表
    List<TrainingFeedback> findByUserIdAndPlanIdOrderByFeedbackDateDesc(Long userId, Long planId);
}