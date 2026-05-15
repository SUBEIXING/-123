package com.hxx.gym.repository;

import com.hxx.gym.entity.TrainingPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingPlanRepository extends JpaRepository<TrainingPlan, Long> {
    List<TrainingPlan> findByUserId(Long userId);
    List<TrainingPlan> findByUserIdOrderByCreateTimeDesc(Long userId);
}