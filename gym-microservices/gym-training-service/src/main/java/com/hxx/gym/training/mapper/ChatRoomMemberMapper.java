package com.hxx.gym.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.training.entity.ChatRoomMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatRoomMemberMapper extends BaseMapper<ChatRoomMember> {
    List<ChatRoomMember> getMembersByRoomId(@Param("roomId") Integer roomId);
    List<ChatRoomMember> getRoomsByUserId(@Param("userId") Integer userId);
    int updateMember(ChatRoomMember member);
    int deleteMember(@Param("roomId") Integer roomId, @Param("userId") Integer userId);
}
