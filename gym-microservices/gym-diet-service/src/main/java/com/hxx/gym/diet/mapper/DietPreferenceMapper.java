package com.hxx.gym.diet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.diet.entity.DietPreference;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DietPreferenceMapper extends BaseMapper<DietPreference> {
    DietPreference findByUserId(@Param("userId") Long userId);
}
