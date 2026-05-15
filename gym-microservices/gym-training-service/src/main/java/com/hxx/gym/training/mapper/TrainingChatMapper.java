package com.hxx.gym.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.training.entity.TrainingChat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TrainingChatMapper extends BaseMapper<TrainingChat> {
    List<TrainingChat> getChatsByUserId(@Param("userId") Long userId);
    int updateStatus(@Param("id") Long id, @Param("status") String status);
    int deleteByUserId(@Param("userId") Long userId);
}
