package com.hxx.gym.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {
    
    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;
    
    // 设置缓存
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        }
    }
    
    // 获取缓存
    public Object get(String key) {
        if (redisTemplate != null) {
            return redisTemplate.opsForValue().get(key);
        }
        return null;
    }
    
    // 删除缓存
    public void delete(String key) {
        if (redisTemplate != null) {
            redisTemplate.delete(key);
        }
    }
    
    // 缓存训练进度
    public void cacheTrainingProgress(Long userId, Integer progress) {
        if (redisTemplate != null) {
            String key = "training_progress:" + userId;
            redisTemplate.opsForValue().set(key, progress, 7, TimeUnit.DAYS);
        }
    }
    
    // 获取训练进度
    public Integer getTrainingProgress(Long userId) {
        if (redisTemplate != null) {
            String key = "training_progress:" + userId;
            Object value = redisTemplate.opsForValue().get(key);
            return value != null ? (Integer) value : 0;
        }
        return 0;
    }
    
    // 缓存用户当前训练计划
    public void cacheCurrentTrainingPlan(Long userId, Long planId) {
        if (redisTemplate != null) {
            String key = "current_training_plan:" + userId;
            redisTemplate.opsForValue().set(key, planId, 30, TimeUnit.DAYS);
        }
    }
    
    // 获取用户当前训练计划
    public Long getCurrentTrainingPlan(Long userId) {
        if (redisTemplate != null) {
            String key = "current_training_plan:" + userId;
            Object value = redisTemplate.opsForValue().get(key);
            return value != null ? (Long) value : null;
        }
        return null;
    }
}