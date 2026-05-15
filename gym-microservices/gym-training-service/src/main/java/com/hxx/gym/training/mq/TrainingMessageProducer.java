package com.hxx.gym.training.mq;

import com.hxx.gym.common.mq.MqConstants;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class TrainingMessageProducer {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendPlanGeneratedMessage(Long planId, Long userId) {
        Map<String, Object> msg = baseMessage(planId, userId);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_TRAINING,
                MqConstants.ROUTING_TRAINING_PLAN_GENERATED, msg);
    }

    public void sendPlanUpdatedMessage(Long planId, Long userId) {
        Map<String, Object> msg = baseMessage(planId, userId);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_TRAINING,
                MqConstants.ROUTING_TRAINING_PLAN_UPDATED, msg);
    }

    public void sendPlanDeletedMessage(Long planId, Long userId) {
        Map<String, Object> msg = baseMessage(planId, userId);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_TRAINING,
                MqConstants.ROUTING_TRAINING_PLAN_DELETED, msg);
    }

    public void sendRecordCreatedMessage(Long recordId, Long userId) {
        Map<String, Object> msg = baseMessage(recordId, userId);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_TRAINING,
                MqConstants.ROUTING_TRAINING_RECORD_CREATED, msg);
    }

    private Map<String, Object> baseMessage(Long id, Long userId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("id", id);
        msg.put("planId", id);  // 兼容旧字段
        msg.put("recordId", id);
        msg.put("userId", userId);
        msg.put("timestamp", System.currentTimeMillis());
        return msg;
    }
}
