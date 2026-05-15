package com.hxx.gym.training.service.impl;

import com.hxx.gym.training.entity.ChatRoom;
import com.hxx.gym.training.entity.ChatRoomMember;
import com.hxx.gym.training.mapper.ChatRoomMapper;
import com.hxx.gym.training.mapper.ChatRoomMemberMapper;
import com.hxx.gym.training.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import com.hxx.gym.common.aop.Log;

@Service
public class ChatRoomServiceImpl implements ChatRoomService {

    @Autowired
    private ChatRoomMapper chatRoomMapper;

    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CHAT_ROOMS_KEY_PREFIX = "chat:rooms:user:";
    private static final String CHAT_ROOM_KEY_PREFIX = "chat:room:";
    private static final long CACHE_EXPIRE_TIME = 3600; // 1小时

    @Log("Create chat room")
    @Override
    public ChatRoom createRoom(ChatRoom chatRoom, List<Integer> memberIds) {
        chatRoom.setCreateTime(new Date());
        chatRoom.setUpdateTime(new Date());
        chatRoom.setStatus("ACTIVE");
        
        // 创建聊天房，MyBatis会自动设置生成的主键到chatRoom对象
        chatRoomMapper.insert(chatRoom);
        
        Integer roomId = chatRoom.getId();

        // 添加创建者为成员
        ChatRoomMember creatorMember = new ChatRoomMember();
        creatorMember.setRoomId(roomId);
        creatorMember.setUserId(chatRoom.getCreatorId());
        creatorMember.setRole("ADMIN");
        creatorMember.setJoinTime(new Date());
        creatorMember.setStatus("ACTIVE");
        chatRoomMemberMapper.insert(creatorMember);

        // 添加其他成员
        if (memberIds != null && !memberIds.isEmpty()) {
            for (Integer memberId : memberIds) {
                if (!memberId.equals(chatRoom.getCreatorId())) {
                    ChatRoomMember member = new ChatRoomMember();
                    member.setRoomId(roomId);
                    member.setUserId(memberId);
                    member.setRole("MEMBER");
                    member.setJoinTime(new Date());
                    member.setStatus("ACTIVE");
                    chatRoomMemberMapper.insert(member);
                }
            }
        }

        // 清除用户的聊天室列表缓存，以便重新加载
        redisTemplate.delete(CHAT_ROOMS_KEY_PREFIX + chatRoom.getCreatorId());
        if (memberIds != null) {
            for (Integer memberId : memberIds) {
                redisTemplate.delete(CHAT_ROOMS_KEY_PREFIX + memberId);
            }
        }

        return chatRoom;
    }

    @Override
    public ChatRoom getRoomById(Integer id) {
        String key = CHAT_ROOM_KEY_PREFIX + id;
        // 先从缓存获取
        ChatRoom chatRoom = (ChatRoom) redisTemplate.opsForValue().get(key);
        if (chatRoom == null) {
            // 缓存未命中，从数据库获取
            chatRoom = chatRoomMapper.selectById(id);
            if (chatRoom != null) {
                // 存入缓存
                redisTemplate.opsForValue().set(key, chatRoom, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
            }
        }
        return chatRoom;
    }

    @Override
    public List<ChatRoom> getRoomsByUserId(Integer userId) {
        String key = CHAT_ROOMS_KEY_PREFIX + userId;
        // 先从缓存获取
        List<ChatRoom> chatRooms = (List<ChatRoom>) redisTemplate.opsForValue().get(key);
        if (chatRooms == null) {
            // 缓存未命中，从数据库获取
            chatRooms = chatRoomMapper.getRoomsByUserId(userId);
            if (chatRooms != null) {
                // 存入缓存
                redisTemplate.opsForValue().set(key, chatRooms, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
            }
        }
        return chatRooms;
    }

    @Override
    public ChatRoom updateRoom(ChatRoom chatRoom) {
        chatRoom.setUpdateTime(new Date());
        chatRoomMapper.updateById(chatRoom);
        
        // 清除缓存
        String roomKey = CHAT_ROOM_KEY_PREFIX + chatRoom.getId();
        redisTemplate.delete(roomKey);
        
        // 清除相关用户的聊天室列表缓存
        List<ChatRoomMember> members = chatRoomMemberMapper.getMembersByRoomId(chatRoom.getId());
        for (ChatRoomMember member : members) {
            redisTemplate.delete(CHAT_ROOMS_KEY_PREFIX + member.getUserId());
        }
        
        return chatRoom;
    }

    @Override
    public void deleteRoom(Integer id) {
        // 先获取聊天室信息，以便清除相关缓存
        List<ChatRoomMember> members = chatRoomMemberMapper.getMembersByRoomId(id);
        
        chatRoomMapper.deleteRoom(id);
        
        // 清除缓存
        String roomKey = CHAT_ROOM_KEY_PREFIX + id;
        redisTemplate.delete(roomKey);
        
        // 清除相关用户的聊天室列表缓存
        for (ChatRoomMember member : members) {
            redisTemplate.delete(CHAT_ROOMS_KEY_PREFIX + member.getUserId());
        }
    }

    @Override
    public void addMember(Integer roomId, Integer userId, String role) {
        ChatRoomMember member = new ChatRoomMember();
        member.setRoomId(roomId);
        member.setUserId(userId);
        member.setRole(role);
        member.setJoinTime(new Date());
        member.setStatus("ACTIVE");
        chatRoomMemberMapper.insert(member);
        
        // 清除相关缓存
        redisTemplate.delete(CHAT_ROOMS_KEY_PREFIX + userId);
        
        // 清除聊天室信息缓存
        redisTemplate.delete(CHAT_ROOM_KEY_PREFIX + roomId);
    }

    @Override
    public void removeMember(Integer roomId, Integer userId) {
        chatRoomMemberMapper.deleteMember(roomId, userId);
        
        // 清除相关缓存
        redisTemplate.delete(CHAT_ROOMS_KEY_PREFIX + userId);
        
        // 清除聊天室信息缓存
        redisTemplate.delete(CHAT_ROOM_KEY_PREFIX + roomId);
    }

    @Override
    public List<ChatRoomMember> getMembersByRoomId(Integer roomId) {
        return chatRoomMemberMapper.getMembersByRoomId(roomId);
    }
}
