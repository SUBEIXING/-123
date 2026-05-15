package com.hxx.gym.websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    // 发送私聊消息
    @MessageMapping("/sendPrivateMessage")
    public void sendPrivateMessage(@Payload Message message) {
        // 发送给指定接收者
        messagingTemplate.convertAndSendToUser(
                message.getReceiverId().toString(), "/queue/messages", message);
        // 发送给发送者自己，用于显示
        messagingTemplate.convertAndSendToUser(
                message.getSenderId().toString(), "/queue/messages", message);
    }
    
    // 发送广播消息
    @MessageMapping("/sendPublicMessage")
    @SendTo("/topic/public")
    public Message sendPublicMessage(@Payload Message message) {
        return message;
    }
    
    // 用户加入聊天室
    @MessageMapping("/addUser")
    @SendTo("/topic/public")
    public Message addUser(@Payload Message message, SimpMessageHeaderAccessor headerAccessor) {
        // 将用户名添加到WebSocket会话中
        headerAccessor.getSessionAttributes().put("userId", message.getSenderId());
        message.setContent("加入了聊天室");
        return message;
    }
}