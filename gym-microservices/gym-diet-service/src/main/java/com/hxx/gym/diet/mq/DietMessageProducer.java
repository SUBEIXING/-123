package com.hxx.gym.diet.mq;

import com.hxx.gym.common.mq.MqConstants;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class DietMessageProducer {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendAdviceGeneratedMessage(Long adviceId, Long userId) {
        Map<String, Object> msg = baseMessage(userId);
        msg.put("adviceId", adviceId);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_DIET,
                MqConstants.ROUTING_DIET_ADVICE_GENERATED, msg);
    }

    public void sendRecordCreatedMessage(Long recordId, Long userId) {
        Map<String, Object> msg = baseMessage(userId);
        msg.put("recordId", recordId);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_DIET,
                MqConstants.ROUTING_DIET_RECORD_CREATED, msg);
    }

    public void sendAnalysisCompletedMessage(Long analysisId, Long userId) {
        Map<String, Object> msg = baseMessage(userId);
        msg.put("analysisId", analysisId);
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_DIET,
                MqConstants.ROUTING_DIET_ANALYSIS_COMPLETED, msg);
    }

    private Map<String, Object> baseMessage(Long userId) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("userId", userId);
        msg.put("timestamp", System.currentTimeMillis());
        return msg;
    }
}
