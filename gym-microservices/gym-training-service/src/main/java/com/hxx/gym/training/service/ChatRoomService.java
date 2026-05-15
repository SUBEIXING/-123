package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.ChatRoom;
import com.hxx.gym.training.entity.ChatRoomMember;
import java.util.List;

public interface ChatRoomService {
    ChatRoom createRoom(ChatRoom chatRoom, List<Integer> memberIds);
    ChatRoom getRoomById(Integer id);
    List<ChatRoom> getRoomsByUserId(Integer userId);
    ChatRoom updateRoom(ChatRoom chatRoom);
    void deleteRoom(Integer id);
    void addMember(Integer roomId, Integer userId, String role);
    void removeMember(Integer roomId, Integer userId);
    List<ChatRoomMember> getMembersByRoomId(Integer roomId);
}
