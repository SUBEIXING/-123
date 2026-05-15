package com.hxx.gym.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.training.entity.Friend;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FriendMapper extends BaseMapper<Friend> {
    List<Friend> getFriendsByUserId(@Param("userId") Integer userId);
    List<Friend> getFriendRequestsByUserId(@Param("userId") Integer userId);
    Friend getFriendByUserIds(@Param("userId") Integer userId, @Param("friendId") Integer friendId);
    int deleteFriend(@Param("userId") Integer userId, @Param("friendId") Integer friendId);
}
