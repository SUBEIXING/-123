package com.hxx.gym.diet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.diet.entity.DietAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

@Mapper
public interface DietAnalysisMapper extends BaseMapper<DietAnalysis> {
    DietAnalysis findLatestByUserId(@Param("userId") Long userId);
    List<DietAnalysis> findByUserId(@Param("userId") Long userId);
    List<DietAnalysis> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
}
