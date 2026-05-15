package com.hxx.gym.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.training.entity.TrainingAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

@Mapper
public interface TrainingAnalysisMapper extends BaseMapper<TrainingAnalysis> {
    TrainingAnalysis findLatestByUserId(@Param("userId") Long userId);
    List<TrainingAnalysis> findByUserId(@Param("userId") Long userId);
    List<TrainingAnalysis> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
}
