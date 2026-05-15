package com.hxx.gym.user.service.impl;

import com.hxx.gym.user.entity.BodyData;
import com.hxx.gym.user.mapper.BodyDataMapper;
import com.hxx.gym.user.mq.UserMessageProducer;
import com.hxx.gym.user.service.BodyDataService;
import com.hxx.gym.common.aop.Log;
import com.hxx.gym.common.cache.RedisCacheUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class BodyDataServiceImpl implements BodyDataService {

    @Autowired
    private BodyDataMapper bodyDataMapper;

    @Autowired(required = false)
    private RedisCacheUtil cacheUtil;

    @Autowired(required = false)
    private UserMessageProducer mqProducer;

    private static final String CACHE_LATEST = "user:bodyData:latest:";
    private static final String CACHE_LIST = "user:bodyData:list:";
    private static final long CACHE_TTL = 30;

    @Log("Add body data")
    @Override
    public void addBodyData(BodyData bodyData) {
        // 1. 写DB
        bodyData.setCreateTime(new Date());
        bodyData.setUpdateTime(new Date());
        bodyDataMapper.insert(bodyData);
        // 2. 删除缓存（Cache Aside）
        evictCache(CACHE_LATEST + bodyData.getUserId());
        evictCache(CACHE_LIST + bodyData.getUserId());
        // 3. MQ通知
        sendMq(() -> mqProducer.sendBodyDataUpdatedMessage(bodyData.getUserId()));
    }

    @Override
    public List<BodyData> getBodyDataList(Long userId) {
        String key = CACHE_LIST + userId;
        if (cacheUtil != null) {
            return cacheUtil.queryWithSafe(key, key, List.class,
                    () -> bodyDataMapper.findByUserId(userId), CACHE_TTL);
        }
        return bodyDataMapper.findByUserId(userId);
    }

    @Override
    public BodyData getLatestBodyData(Long userId) {
        String key = CACHE_LATEST + userId;
        if (cacheUtil != null) {
            return cacheUtil.queryWithSafe(key, key, BodyData.class,
                    () -> bodyDataMapper.findLatestByUserId(userId), CACHE_TTL);
        }
        return bodyDataMapper.findLatestByUserId(userId);
    }

    @Log("Delete body data")
    @Override
    public void deleteBodyData(Long id, Long userId) {
        BodyData bodyData = bodyDataMapper.selectById(id);
        if (bodyData == null) throw new RuntimeException("身体数据不存在");
        if (!bodyData.getUserId().equals(userId)) throw new RuntimeException("无权删除其他用户的身体数据");
        bodyDataMapper.deleteById(id);
        evictCache(CACHE_LATEST + userId);
        evictCache(CACHE_LIST + userId);
        sendMq(() -> mqProducer.sendBodyDataUpdatedMessage(userId));
    }

    private void evictCache(String key) { if (cacheUtil != null) cacheUtil.evictCache(key); }
    private void sendMq(Runnable task) { if (mqProducer != null) { try { task.run(); } catch (Exception e) {} } }
}
