package com.hxx.gym.training.controller;

import com.hxx.gym.common.util.JwtUtil;
import com.hxx.gym.training.entity.ChatRoomMember;
import com.hxx.gym.training.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

@Controller
public class MessageController {

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ChatRoomService chatRoomService;

    private static final String PRIVATE_CHAT_KEY_PREFIX = "chat:private:";
    private static final long CHAT_EXPIRE_TIME = 7 * 24 * 3600; // 7天

    // 发送私人消息
    @MessageMapping("/sendPrivateMessage")
    public void sendPrivateMessage(@Payload Map<String, Object> message) {
        Long receiverId = Long.valueOf(message.get("receiverId").toString());
        Long senderId = Long.valueOf(message.get("senderId").toString());

        // 防止自己给自己发消息
        if (senderId.equals(receiverId)) return;
        
        // 发送消息到指定用户的队列
        messagingTemplate.convertAndSendToUser(receiverId.toString(), "/queue/messages", message);
        // 发送消息到发送者的队列，用于显示自己发送的消息
        messagingTemplate.convertAndSendToUser(senderId.toString(), "/queue/messages", message);
        
        // 存储消息到Redis，确保聊天记录的隔离和持久化
        storeMessageToRedis(senderId, receiverId, message);
    }
    
    // 存储消息到Redis
    private void storeMessageToRedis(Long userId1, Long userId2, Map<String, Object> message) {
        // 生成聊天会话的唯一键，确保顺序一致
        String chatKey = PRIVATE_CHAT_KEY_PREFIX + Math.min(userId1, userId2) + ":" + Math.max(userId1, userId2);
        
        // 从Redis获取现有消息列表
        List<Map<String, Object>> messages = (List<Map<String, Object>>) redisTemplate.opsForValue().get(chatKey);
        if (messages == null) {
            messages = new ArrayList<>();
        }
        
        // 添加新消息
        messages.add(message);
        
        // 限制消息数量，只保留最近100条
        if (messages.size() > 100) {
            messages = messages.subList(messages.size() - 100, messages.size());
        }
        
        // 存储回Redis，并设置过期时间
        redisTemplate.opsForValue().set(chatKey, messages, CHAT_EXPIRE_TIME, TimeUnit.SECONDS);
    }

    // 广播消息（聊天室使用）
    @MessageMapping("/broadcast")
    @SendTo("/topic/messages")
    public Map<String, Object> broadcastMessage(@Payload Map<String, Object> message) {
        return message;
    }

    // 获取聊天室历史消息
    @org.springframework.web.bind.annotation.GetMapping("/chat/room/{roomId}/messages")
    @org.springframework.web.bind.annotation.ResponseBody
    public Object getRoomMessages(
            @org.springframework.web.bind.annotation.PathVariable Long roomId,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        if (token == null || token.isEmpty()) {
            return com.hxx.gym.common.result.Result.fail(401, "未授权访问");
        }
        
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        Long currentUserId;
        try {
            currentUserId = jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            return com.hxx.gym.common.result.Result.fail(401, "无效的访问令牌");
        }
        
        List<ChatRoomMember> members = chatRoomService.getMembersByRoomId(roomId.intValue());
        boolean isMember = members.stream().anyMatch(member -> member.getUserId().equals(currentUserId.intValue()) && "ACTIVE".equals(member.getStatus()));
        
        if (!isMember) {
            return com.hxx.gym.common.result.Result.fail(403, "无权访问该聊天室");
        }
        
        String roomKey = "chat:room:" + roomId;
        List<Map<String, Object>> messages = (List<Map<String, Object>>) redisTemplate.opsForValue().get(roomKey);
        return com.hxx.gym.common.result.Result.success(messages != null ? messages : new ArrayList<>());
    }

    // 聊天室消息（持久化 + 广播）
    @MessageMapping("/sendRoomMessage")
    public void sendRoomMessage(@Payload Map<String, Object> message) {
        Long roomId = Long.valueOf(message.get("roomId").toString());
        message.put("roomId", roomId);

        // 存储到 Redis
        String roomKey = "chat:room:" + roomId;
        List<Map<String, Object>> messages = (List<Map<String, Object>>) redisTemplate.opsForValue().get(roomKey);
        if (messages == null) messages = new ArrayList<>();
        messages.add(message);
        if (messages.size() > 100) messages = messages.subList(messages.size() - 100, messages.size());
        redisTemplate.opsForValue().set(roomKey, messages, 7, TimeUnit.DAYS);

        // 广播到房间
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }
}
