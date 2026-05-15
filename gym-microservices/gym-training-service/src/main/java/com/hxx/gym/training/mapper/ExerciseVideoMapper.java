package com.hxx.gym.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.training.entity.ExerciseVideo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface ExerciseVideoMapper extends BaseMapper<ExerciseVideo> {
    // 增加观看次数
    @Update("UPDATE exercise_video SET view_count = view_count + 1, update_time = #{updateTime} WHERE id = #{id}")
    void incrementViewCount(@Param("id") Long id, @Param("updateTime") Date updateTime);

    // 增加点赞次数
    @Update("UPDATE exercise_video SET like_count = like_count + 1, update_time = #{updateTime} WHERE id = #{id}")
    void incrementLikeCount(@Param("id") Long id, @Param("updateTime") Date updateTime);
}