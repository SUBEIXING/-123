package com.hxx.gym.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.training.entity.TrainingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

@Mapper
public interface TrainingRecordMapper extends BaseMapper<TrainingRecord> {
    List<TrainingRecord> findByUserId(@Param("userId") Long userId);
    List<TrainingRecord> findByUserIdAndDate(@Param("userId") Long userId, @Param("date") String date);
    List<TrainingRecord> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
}
