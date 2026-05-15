package com.hxx.gym.diet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.diet.entity.DietaryAdvice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface DietaryAdviceMapper extends BaseMapper<DietaryAdvice> {
    DietaryAdvice findLatestByUserId(@Param("userId") Long userId);
    List<DietaryAdvice> findByUserId(@Param("userId") Long userId);
}
