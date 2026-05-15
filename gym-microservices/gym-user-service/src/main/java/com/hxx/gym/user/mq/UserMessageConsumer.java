package com.hxx.gym.user.mq;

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
 * 用户服务消息消费者
 * 职责：接收MQ消息，执行缓存失效/刷新、成就检查通知
 */
@Component
public class UserMessageConsumer {
    private static final Logger log = LoggerFactory.getLogger(UserMessageConsumer.class);

    @Autowired(required = false)
    private RedisCacheUtil cacheUtil;

    @RabbitListener(queues = MqConstants.QUEUE_USER_ACHIEVEMENT_UNLOCKED)
    public void handleAchievementUnlocked(Map<String, Object> message) {
        Long userId = toLong(message.get("userId"));
        log.info("Achievement unlocked: userId={}, achievementId={}", userId, message.get("achievementId"));
        invalidateCache("user:achievements:" + userId);
    }

    @RabbitListener(queues = MqConstants.QUEUE_USER_BODY_DATA_UPDATED)
    public void handleBodyDataUpdated(Map<String, Object> message) {
        Long userId = toLong(message.get("userId"));
        log.info("Body data updated: userId={}", userId);
        invalidateCache("user:bodyData:latest:" + userId);
        invalidateCache("user:bodyData:list:" + userId);
    }

    @RabbitListener(queues = MqConstants.QUEUE_USER_FITNESS_GOAL_UPDATED)
    public void handleFitnessGoalUpdated(Map<String, Object> message) {
        Long userId = toLong(message.get("userId"));
        log.info("Fitness goal updated: userId={}", userId);
        invalidateCache("user:fitnessGoal:latest:" + userId);
        invalidateCache("user:fitnessGoal:list:" + userId);
    }

    @RabbitListener(queues = MqConstants.QUEUE_USER_PROFILE_UPDATED)
    public void handleProfileUpdated(Map<String, Object> message) {
        Long userId = toLong(message.get("userId"));
        log.info("User profile updated: userId={}", userId);
        invalidateCache("user:profile:" + userId);
    }

    @RabbitListener(queues = MqConstants.QUEUE_NOTIFICATION_SEND)
    public void handleNotificationSend(Map<String, Object> message) {
        log.info("Notification event: userId={}, title={}", message.get("userId"), message.get("title"));
    }

    @RabbitListener(queues = MqConstants.QUEUE_NOTIFICATION_ACHIEVEMENT)
    public void handleNotificationAchievement(Map<String, Object> message) {
        log.info("Achievement notification: userId={}, achievementName={}",
                message.get("userId"), message.get("achievementName"));
    }

    // ==================== 缓存同步事件 ====================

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

    private void invalidateCache(String key) {
        if (cacheUtil != null) {
            cacheUtil.evictCache(key);
        }
    }

    private Long toLong(Object val) {
        if (val instanceof Long) return (Long) val;
        if (val instanceof Integer) return ((Integer) val).longValue();
        if (val instanceof String) return Long.parseLong((String) val);
        return null;
    }
}
