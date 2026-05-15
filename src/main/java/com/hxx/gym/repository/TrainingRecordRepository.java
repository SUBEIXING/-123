package com.hxx.gym.repository;

import com.hxx.gym.entity.TrainingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface TrainingRecordRepository extends JpaRepository<TrainingRecord, Long> {
    List<TrainingRecord> findByUserId(Long userId);
    List<TrainingRecord> findByPlanId(Long planId);
    Long countByUserId(Long userId);
    
    @Query("SELECT SUM(tr.duration) FROM TrainingRecord tr WHERE tr.userId = :userId")
    Long sumDurationByUserId(@Param("userId") Long userId);
    
    @Query("SELECT AVG(tr.completionRate) FROM TrainingRecord tr WHERE tr.userId = :userId")
    Double avgCompletionRateByUserId(@Param("userId") Long userId);
    
    List<TrainingRecord> findByUserIdAndExerciseDateBetween(Long userId, Date startDate, Date endDate);
    @Query("SELECT id FROM TrainingRecord WHERE userId = :userId")
    List<Long> findIdsByUserId(@Param("userId") Long userId);
}