package com.hxx.gym.websocket;

import lombok.Data;

@Data
public class Message {
    private Long senderId;
    private Long receiverId;
    private String content;
    private String type;
    private String timestamp;
}