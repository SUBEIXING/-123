package com.hxx.gym.diet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.diet.entity.DietaryRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

@Mapper
public interface DietaryRecordMapper extends BaseMapper<DietaryRecord> {
    List<DietaryRecord> findByUserId(@Param("userId") Long userId);
    List<DietaryRecord> findByUserIdAndDate(@Param("userId") Long userId, @Param("date") String date);
    List<DietaryRecord> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
}
