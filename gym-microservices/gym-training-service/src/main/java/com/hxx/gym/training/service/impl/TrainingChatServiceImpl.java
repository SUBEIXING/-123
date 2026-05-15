package com.hxx.gym.training.service.impl;

import com.hxx.gym.training.entity.TrainingChat;
import com.hxx.gym.training.mapper.TrainingChatMapper;
import com.hxx.gym.training.service.AIService;
import com.hxx.gym.training.service.TrainingChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TrainingChatServiceImpl implements TrainingChatService {

    @Autowired
    private TrainingChatMapper trainingChatMapper;

    @Autowired
    private AIService aiService;

    @Override
    public void addChat(TrainingChat chat) {
        chat.setSendTime(new Date());
        chat.setStatus("SENT");
        trainingChatMapper.insert(chat);
    }

    @Override
    public List<TrainingChat> getChatsByUserId(Long userId) {
        return trainingChatMapper.getChatsByUserId(userId);
    }

    @Override
    public void updateStatus(Long id, String status) {
        trainingChatMapper.updateStatus(id, status);
    }

    @Override
    public void deleteByUserId(Long userId) {
        trainingChatMapper.deleteByUserId(userId);
    }

    @Override
    public String generateCoachResponse(String userMessage) {
        // 使用AI服务生成教练回复
        try {
            String prompt = "你是一位专业的健身教练，正在与用户进行咨询。用户说：" + userMessage + "\n请你以专业、友好的语气回答用户的问题，提供实用的健身建议。";
            return aiService.generateCoachResponse(prompt);
        } catch (Exception e) {
            e.printStackTrace();
            return "抱歉，我暂时无法回答你的问题，请稍后再试。";
        }
    }
}
