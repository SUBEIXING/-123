package com.hxx.gym.repository;

import com.hxx.gym.entity.TrainingProgressLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingProgressLogRepository extends JpaRepository<TrainingProgressLog, Long> {
    
    List<TrainingProgressLog> findByUserId(Long userId);
    
    List<TrainingProgressLog> findByPlanId(Long planId);
    
    List<TrainingProgressLog> findByUserIdAndPlanId(Long userId, Long planId);
}
