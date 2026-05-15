package com.hxx.gym.diet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.entity.FitnessGoal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FitnessGoalMapper extends BaseMapper<FitnessGoal> {

    @Select("SELECT * FROM fitness_goal WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT 1")
    List<FitnessGoal> findTopByUserIdOrderByCreateTimeDesc(Long userId);
}