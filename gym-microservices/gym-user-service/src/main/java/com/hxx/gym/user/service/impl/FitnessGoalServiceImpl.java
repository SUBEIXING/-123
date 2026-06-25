package com.hxx.gym.user.service.impl;

import com.hxx.gym.user.entity.FitnessGoal;
import com.hxx.gym.user.mapper.FitnessGoalMapper;
import com.hxx.gym.user.mq.UserMessageProducer;
import com.hxx.gym.user.service.FitnessGoalService;
import com.hxx.gym.common.aop.Log;
import com.hxx.gym.common.cache.RedisCacheUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class FitnessGoalServiceImpl implements FitnessGoalService {

    @Autowired
    private FitnessGoalMapper fitnessGoalMapper;

    @Autowired(required = false)
    private RedisCacheUtil cacheUtil;

    @Autowired(required = false)
    private UserMessageProducer mqProducer;

    private static final String CACHE_LATEST = "user:fitnessGoal:latest:";
    private static final String CACHE_LIST = "user:fitnessGoal:list:";
    private static final long CACHE_TTL = 60;

    @Log("Add fitness goal")
    @Override
    public FitnessGoal addFitnessGoal(FitnessGoal fitnessGoal) {
        fitnessGoal.setCreateTime(new Date());
        fitnessGoal.setUpdateTime(new Date());
        fitnessGoalMapper.insert(fitnessGoal);
        evictCache(CACHE_LATEST + fitnessGoal.getUserId());
        evictCache(CACHE_LIST + fitnessGoal.getUserId());
        addBloom(CACHE_LATEST + fitnessGoal.getUserId());
        addBloom(CACHE_LIST + fitnessGoal.getUserId());
        sendMq(() -> mqProducer.sendFitnessGoalUpdatedMessage(fitnessGoal.getUserId()));
        return fitnessGoal;
    }

    @Override
    public List<FitnessGoal> getFitnessGoalList(Long userId) {
        String key = CACHE_LIST + userId;
        if (cacheUtil != null) {
            return cacheUtil.queryWithSafe(key, key, List.class,
                    () -> fitnessGoalMapper.findByUserId(userId), CACHE_TTL);
        }
        return fitnessGoalMapper.findByUserId(userId);
    }

    @Override
    public FitnessGoal getLatestFitnessGoal(Long userId) {
        String key = CACHE_LATEST + userId;
        if (cacheUtil != null) {
            return cacheUtil.queryWithSafe(key, key, FitnessGoal.class,
                    () -> fitnessGoalMapper.findLatestByUserId(userId), CACHE_TTL);
        }
        return fitnessGoalMapper.findLatestByUserId(userId);
    }

    @Log("Update fitness goal")
    @Override
    public void updateFitnessGoal(FitnessGoal fitnessGoal) {
        fitnessGoal.setUpdateTime(new Date());
        fitnessGoalMapper.updateById(fitnessGoal);
        evictCache(CACHE_LATEST + fitnessGoal.getUserId());
        evictCache(CACHE_LIST + fitnessGoal.getUserId());
        addBloom(CACHE_LATEST + fitnessGoal.getUserId());
        addBloom(CACHE_LIST + fitnessGoal.getUserId());
        sendMq(() -> mqProducer.sendFitnessGoalUpdatedMessage(fitnessGoal.getUserId()));
    }

    @Log("Delete fitness goal")
    @Override
    public void deleteFitnessGoal(Long id) {
        FitnessGoal goal = fitnessGoalMapper.selectById(id);
        if (goal == null) return;
        fitnessGoalMapper.deleteById(id);
        evictCache(CACHE_LATEST + goal.getUserId());
        evictCache(CACHE_LIST + goal.getUserId());
        sendMq(() -> mqProducer.sendFitnessGoalUpdatedMessage(goal.getUserId()));
    }

    private void evictCache(String key) { if (cacheUtil != null) cacheUtil.evictCache(key); }
    private void addBloom(String key) { if (cacheUtil != null) cacheUtil.addToBloom(key); }
    private void sendMq(Runnable task) { if (mqProducer != null) { try { task.run(); } catch (Exception e) {} } }
}
