package com.hxx.gym.training.mq;

import com.hxx.gym.common.cache.RedisCacheUtil;
import com.hxx.gym.common.mq.CacheInvalidateMessage;
import com.hxx.gym.common.mq.MqConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 训练服务消息消费者
 * 职责：接收MQ消息，执行缓存失效/刷新、异步通知等操作
 */
@Component
public class TrainingMessageConsumer {
    private static final Logger log = LoggerFactory.getLogger(TrainingMessageConsumer.class);

    @Autowired(required = false)
    private RedisCacheUtil cacheUtil;

    // ==================== 训练域事件 ====================

    @RabbitListener(queues = MqConstants.QUEUE_TRAINING_PLAN_GENERATED)
    public void handlePlanGenerated(Map<String, Object> message) {
        log.info("Training plan generated: planId={}, userId={}", message.get("planId"), message.get("userId"));
        // 清除该用户的训练计划列表缓存
        invalidateCache("training:plans:user:" + message.get("userId"));
    }

    @RabbitListener(queues = MqConstants.QUEUE_TRAINING_RECORD_CREATED)
    public void handleRecordCreated(Map<String, Object> message) {
        log.info("Training record created: recordId={}, userId={}", message.get("recordId"), message.get("userId"));
        // 清除该用户的训练记录缓存
        invalidateCache("training:records:user:" + message.get("userId"));
        // 清除训练进度缓存
        invalidateCache("training:progress:user:" + message.get("userId"));
    }

    @RabbitListener(queues = MqConstants.QUEUE_TRAINING_PLAN_UPDATED)
    public void handlePlanUpdated(Map<String, Object> message) {
        log.info("Training plan updated: planId={}, userId={}", message.get("planId"), message.get("userId"));
        invalidateCache("training:plan:" + message.get("planId"));
        invalidateCache("training:plans:user:" + message.get("userId"));
    }

    @RabbitListener(queues = MqConstants.QUEUE_TRAINING_PLAN_DELETED)
    public void handlePlanDeleted(Map<String, Object> message) {
        log.info("Training plan deleted: planId={}, userId={}", message.get("planId"), message.get("userId"));
        invalidateCache("training:plan:" + message.get("planId"));
        invalidateCache("training:plans:user:" + message.get("userId"));
    }

    // ==================== 缓存同步事件（跨服务） ====================

    @RabbitListener(queues = MqConstants.QUEUE_CACHE_INVALIDATE)
    public void handleCacheInvalidate(CacheInvalidateMessage message) {
        log.info("Cache invalidate from {}: {} keys", message.getSourceService(),
                message.getCacheKeys() != null ? message.getCacheKeys().size() : 0);
        if (message.getCacheKeys() != null && cacheUtil != null) {
            for (String key : message.getCacheKeys()) {
                cacheUtil.evictCache(key);
            }
        }
    }

    @RabbitListener(queues = MqConstants.QUEUE_NOTIFICATION_SEND)
    public void handleNotification(Map<String, Object> message) {
        log.info("Notification: userId={}, title={}", message.get("userId"), message.get("title"));
    }

    private void invalidateCache(String key) {
        if (cacheUtil != null) {
            cacheUtil.evictCache(key);
        }
    }
}
