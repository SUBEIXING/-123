package com.hxx.gym.diet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.entity.BodyData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BodyDataMapper extends BaseMapper<BodyData> {

    @Select("SELECT * FROM body_data WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<BodyData> findByUserIdOrderByCreateTimeDesc(Long userId);
}