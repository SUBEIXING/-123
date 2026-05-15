package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.TrainingChat;
import java.util.List;

public interface TrainingChatService {
    void addChat(TrainingChat chat);
    List<TrainingChat> getChatsByUserId(Long userId);
    void updateStatus(Long id, String status);
    void deleteByUserId(Long userId);
    String generateCoachResponse(String userMessage);
}
