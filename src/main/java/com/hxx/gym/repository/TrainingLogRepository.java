package com.hxx.gym.repository;

import com.hxx.gym.entity.TrainingLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Date;

@Repository
public interface TrainingLogRepository extends JpaRepository<TrainingLog, Long> {
    // 根据用户ID获取训练日志
    List<TrainingLog> findByUserIdOrderByTrainingDateDesc(Long userId);
    
    // 根据计划ID获取训练日志
    List<TrainingLog> findByPlanIdOrderByTrainingDateDesc(Long planId);
    
    // 根据用户ID和训练日期范围获取训练日志
    List<TrainingLog> findByUserIdAndTrainingDateBetweenOrderByTrainingDateDesc(
            Long userId, Date startDate, Date endDate);
    
    // 根据用户ID和分享状态获取训练日志
    List<TrainingLog> findByUserIdAndShareStatusOrderByTrainingDateDesc(
            Long userId, String shareStatus);
}