package com.hxx.gym.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.training.entity.TrainingPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TrainingPlanMapper extends BaseMapper<TrainingPlan> {
    List<TrainingPlan> findByUserId(@Param("userId") Long userId);
    TrainingPlan findCurrentByUserId(@Param("userId") Long userId);
    List<TrainingPlan> searchByUserIdAndKeyword(@Param("userId") Long userId, @Param("keyword") String keyword);
    List<TrainingPlan> findByTrainerId(@Param("trainerId") Long trainerId);
    List<TrainingPlan> searchByTrainerIdAndKeyword(@Param("trainerId") Long trainerId, @Param("keyword") String keyword);
    List<TrainingPlan> findByUserIds(@Param("userIds") List<Long> userIds);
    List<TrainingPlan> searchByUserIdsAndKeyword(@Param("userIds") List<Long> userIds, @Param("keyword") String keyword);
}
