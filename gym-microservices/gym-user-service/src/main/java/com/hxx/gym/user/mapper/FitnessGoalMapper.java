package com.hxx.gym.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.user.entity.FitnessGoal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FitnessGoalMapper extends BaseMapper<FitnessGoal> {
    List<FitnessGoal> findByUserId(@Param("userId") Long userId);
    FitnessGoal findLatestByUserId(@Param("userId") Long userId);
}
