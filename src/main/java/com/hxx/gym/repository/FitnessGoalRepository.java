package com.hxx.gym.repository;

import com.hxx.gym.entity.FitnessGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FitnessGoalRepository extends JpaRepository<FitnessGoal, Long> {
    FitnessGoal findByUserId(Long userId);
    
    List<FitnessGoal> findByUserIdOrderByCreateTimeDesc(Long userId);
    
    @Query("SELECT f FROM FitnessGoal f WHERE f.userId = :userId ORDER BY f.createTime DESC")
    List<FitnessGoal> findTopByUserIdOrderByCreateTimeDesc(@Param("userId") Long userId);
}