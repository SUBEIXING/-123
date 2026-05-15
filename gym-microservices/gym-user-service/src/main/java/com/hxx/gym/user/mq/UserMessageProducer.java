package com.hxx.gym.user.mq;

import com.hxx.gym.common.mq.MqConstants;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class UserMessageProducer {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendAchievementUnlockedMessage(Long userId, Long achievementId) {
        Map<String, Object> msg = baseMessage(userId);
        msg.put("achievementId", achievementId);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_USER,
                MqConstants.ROUTING_USER_ACHIEVEMENT_UNLOCKED, msg);
    }

    public void sendBodyDataUpdatedMessage(Long userId) {
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_USER,
                MqConstants.ROUTING_USER_BODY_DATA_UPDATED, baseMessage(userId));
    }

    public void sendFitnessGoalUpdatedMessage(Long userId) {
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_USER,
                MqConstants.ROUTING_USER_FITNESS_GOAL_UPDATED, baseMessage(userId));
    }

    public void sendProfileUpdatedMessage(Long userId) {
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_USER,
                MqConstants.ROUTING_USER_PROFILE_UPDATED, baseMessage(userId));
    }

    public void sendNotificationMessage(Long userId, String title, String content) {
        Map<String, Object> msg = baseMessage(userId);
        msg.put("title", title);
        msg.put("content", content);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_NOTIFICATION,
                MqConstants.ROUTING_NOTIFICATION_SEND, msg);
    }

    public void sendAchievementNotification(Long userId, String achievementName) {
        Map<String, Object> msg = baseMessage(userId);
        msg.put("achievementName", achievementName);
        msg.put("title", "成就解锁");
        msg.put("content", "恭喜解锁成就：" + achievementName);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_NOTIFICATION,
                MqConstants.ROUTING_NOTIFICATION_ACHIEVEMENT, msg);
    }

    private Map<String, Object> baseMessage(Long userId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("userId", userId);
        msg.put("timestamp", System.currentTimeMillis());
        return msg;
    }
}
