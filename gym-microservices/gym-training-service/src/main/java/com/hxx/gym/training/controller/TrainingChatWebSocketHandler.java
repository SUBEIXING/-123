package com.hxx.gym.training.controller;

import com.hxx.gym.training.entity.TrainingChat;
import com.hxx.gym.training.service.TrainingChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class TrainingChatWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private TrainingChatService trainingChatService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<Long, WebSocketSession> userSessions = new HashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从session中获取userId
        String query = session.getUri().getQuery();
        if (query != null && query.contains("userId")) {
            String userIdStr = query.split("=")[1];
            Long userId = Long.valueOf(userIdStr);
            userSessions.put(userId, session);
            System.out.println("用户 " + userId + " 建立WebSocket连接");
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 解析消息
        Map<String, Object> messageData = objectMapper.readValue(message.getPayload(), Map.class);
        Long userId = Long.valueOf(messageData.get("userId").toString());
        String content = (String) messageData.get("message");

        // 保存用户消息
        TrainingChat userChat = new TrainingChat();
        userChat.setUserId(userId);
        userChat.setMessage(content);
        userChat.setSenderType("USER");
        userChat.setSendTime(new Date());
        userChat.setStatus("SENT");
        trainingChatService.addChat(userChat);

        // 生成教练回复
        String coachResponse = trainingChatService.generateCoachResponse(content);

        // 保存教练回复
        TrainingChat coachChat = new TrainingChat();
        coachChat.setUserId(userId);
        coachChat.setMessage(coachResponse);
        coachChat.setSenderType("COACH");
        coachChat.setSendTime(new Date());
        coachChat.setStatus("SENT");
        trainingChatService.addChat(coachChat);

        // 构建响应
        Map<String, Object> response = new HashMap<>();
        response.put("userMessage", userChat);
        response.put("coachMessage", coachChat);

        // 发送响应给客户端
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 从session中获取userId并移除
        String query = session.getUri().getQuery();
        if (query != null && query.contains("userId")) {
            String userIdStr = query.split("=")[1];
            Long userId = Long.valueOf(userIdStr);
            userSessions.remove(userId);
            System.out.println("用户 " + userId + " 关闭WebSocket连接");
        }
    }

    // 发送消息给指定用户
    public void sendMessageToUser(Long userId, String message) throws Exception {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            session.sendMessage(new TextMessage(message));
        }
    }
}
