package com.hxx.gym.common.cache;

import com.hxx.gym.common.mq.CacheInvalidateMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Collections;
import java.util.List;

/**
 * 双写一致性工具
 *
 * 策略：
 * 1. Cache Aside：先更新DB → 删除缓存（推荐用于读多写少）
 * 2. Read/Write Through：缓存层负责同步DB（推荐用于一致性要求高）
 * 3. Write Behind：先写缓存 → 异步批量写DB（推荐用于写多读少，可能丢数据）
 * 4. 延迟双删：删缓存 → 更新DB → 延迟再删缓存
 *
 * 当前实现：Cache Aside + MQ异步删除（保证最终一致性）
 */
public class CacheConsistencyUtil {
    private static final Logger log = LoggerFactory.getLogger(CacheConsistencyUtil.class);

    private final RedisCacheUtil cacheUtil;
    private final RabbitTemplate rabbitTemplate;
    private final String sourceService;

    public CacheConsistencyUtil(RedisCacheUtil cacheUtil, RabbitTemplate rabbitTemplate, String sourceService) {
        this.cacheUtil = cacheUtil;
        this.rabbitTemplate = rabbitTemplate;
        this.sourceService = sourceService;
    }

    /**
     * [方案一] Cache Aside — 先更新DB，再删除缓存（推荐）
     *
     * 使用场景：读多写少的数据，如用户信息、训练计划
     *
     * @param cacheKey     缓存key
     * @param dbUpdateTask DB更新操作
     */
    public void updateAndEvict(String cacheKey, Runnable dbUpdateTask) {
        // 1. 更新DB
        dbUpdateTask.run();

        // 2. 删除本地缓存
        cacheUtil.evictCache(cacheKey);

        // 3. 通过MQ通知其他服务删除缓存（保证分布式一致性）
        sendCacheInvalidateMsg(Collections.singletonList(cacheKey), "DELETE");
    }

    /**
     * [方案一扩展] Cache Aside + MQ — 先更新DB，异步通知删除缓存
     */
    public void updateAndEvictAsync(String cacheKey, Runnable dbUpdateTask) {
        // 1. 更新DB
        dbUpdateTask.run();

        // 2. 异步发送缓存失效消息（不阻塞主流程）
        new Thread(() -> {
            cacheUtil.evictCache(cacheKey);
            sendCacheInvalidateMsg(Collections.singletonList(cacheKey), "DELETE");
        }).start();
    }

    /**
     * [方案二] 延迟双删 — 适用于高并发写入场景
     *
     * @param cacheKey     缓存key
     * @param dbUpdateTask DB更新操作
     * @param delayMs      延迟毫秒数（推荐 500-1000ms）
     */
    public void delayedDoubleDelete(String cacheKey, Runnable dbUpdateTask, long delayMs) {
        cacheUtil.delayedDoubleDelete(cacheKey, dbUpdateTask, delayMs);
        // 延迟后也发MQ通知
        new Thread(() -> {
            try {
                Thread.sleep(delayMs + 200);
                sendCacheInvalidateMsg(Collections.singletonList(cacheKey), "DELETE");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    /**
     * [方案三] 批量更新 + 缓存清除
     */
    public void batchUpdateAndEvict(List<String> cacheKeys, Runnable dbBatchTask) {
        dbBatchTask.run();
        cacheUtil.evictCaches(cacheKeys);
        sendCacheInvalidateMsg(cacheKeys, "DELETE");
    }

    /**
     * 发送缓存失效MQ消息
     */
    private void sendCacheInvalidateMsg(List<String> cacheKeys, String action) {
        try {
            CacheInvalidateMessage msg = new CacheInvalidateMessage(cacheKeys, action, sourceService);
            rabbitTemplate.convertAndSend(
                    com.hxx.gym.common.mq.MqConstants.EXCHANGE_CACHE_SYNC,
                    com.hxx.gym.common.mq.MqConstants.ROUTING_CACHE_INVALIDATE,
                    msg);
            log.debug("Sent cache invalidate message: {}", msg);
        } catch (Exception e) {
            log.error("Failed to send cache invalidate message for keys: {}", cacheKeys, e);
        }
    }
}
