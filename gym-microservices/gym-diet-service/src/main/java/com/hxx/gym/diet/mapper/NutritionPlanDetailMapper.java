package com.hxx.gym.diet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.entity.NutritionPlanDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NutritionPlanDetailMapper extends BaseMapper<NutritionPlanDetail> {

    @Select("SELECT * FROM nutrition_plan_detail WHERE plan_id = #{planId}")
    List<NutritionPlanDetail> findByPlanId(Long planId);
}