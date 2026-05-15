package com.hxx.gym.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.training.entity.TrainingPlanDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TrainingPlanDetailMapper extends BaseMapper<TrainingPlanDetail> {
    List<TrainingPlanDetail> findByPlanId(@Param("planId") Long planId);
    List<TrainingPlanDetail> findByPlanIdAndDayNumber(@Param("planId") Long planId, @Param("dayNumber") Integer dayNumber);
    void deleteByPlanId(@Param("planId") Long planId);
}
