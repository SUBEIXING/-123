package com.hxx.gym.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.training.entity.TrainingFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TrainingFeedbackMapper extends BaseMapper<TrainingFeedback> {
    List<TrainingFeedback> findByUserId(@Param("userId") Long userId);
    List<TrainingFeedback> findByPlanId(@Param("planId") Long planId);
}