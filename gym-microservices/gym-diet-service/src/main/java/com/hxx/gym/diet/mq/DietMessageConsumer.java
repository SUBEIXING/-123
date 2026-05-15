package com.hxx.gym.diet.mq;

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
 * 饮食服务消息消费者
 * 职责：接收MQ消息，执行缓存失效/刷新
 */
@Component
public class DietMessageConsumer {
    private static final Logger log = LoggerFactory.getLogger(DietMessageConsumer.class);

    @Autowired(required = false)
    private RedisCacheUtil cacheUtil;

    @RabbitListener(queues = MqConstants.QUEUE_DIET_ADVICE_GENERATED)
    public void handleAdviceGenerated(Map<String, Object> message) {
        log.info("Diet advice generated: adviceId={}, userId={}", message.get("adviceId"), message.get("userId"));
        invalidateCache("diet:advice:user:" + message.get("userId"));
        invalidateCache("diet:advice:latest:" + message.get("userId"));
    }

    @RabbitListener(queues = MqConstants.QUEUE_DIET_RECORD_CREATED)
    public void handleRecordCreated(Map<String, Object> message) {
        log.info("Diet record created: recordId={}, userId={}", message.get("recordId"), message.get("userId"));
        invalidateCache("diet:records:user:" + message.get("userId"));
    }

    @RabbitListener(queues = MqConstants.QUEUE_DIET_ANALYSIS_COMPLETED)
    public void handleAnalysisCompleted(Map<String, Object> message) {
        log.info("Diet analysis completed: analysisId={}, userId={}", message.get("analysisId"), message.get("userId"));
        invalidateCache("diet:analysis:user:" + message.get("userId"));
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
}
