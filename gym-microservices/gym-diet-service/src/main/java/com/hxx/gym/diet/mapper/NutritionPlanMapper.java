package com.hxx.gym.diet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.entity.NutritionPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

@Mapper
public interface NutritionPlanMapper extends BaseMapper<NutritionPlan> {

    @Select("SELECT * FROM nutrition_plan WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<NutritionPlan> findByUserIdOrderByCreateTimeDesc(Long userId);

    @Update("UPDATE nutrition_plan SET approval_status = #{approvalStatus}, update_time = #{updateTime} WHERE id = #{id}")
    int updateApprovalStatus(@Param("id") Long id, @Param("approvalStatus") String approvalStatus, @Param("updateTime") Date updateTime);

    @Select("SELECT * FROM nutrition_plan WHERE approval_status = #{approvalStatus} ORDER BY create_time DESC")
    List<NutritionPlan> findByApprovalStatus(String approvalStatus);

    @Select("SELECT * FROM nutrition_plan ORDER BY create_time DESC")
    List<NutritionPlan> findAll();
}