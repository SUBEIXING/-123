package com.hxx.gym.training.service.impl;

import com.hxx.gym.training.entity.TrainingPlan;
import com.hxx.gym.training.mapper.TrainingPlanMapper;
import com.hxx.gym.training.mq.TrainingMessageProducer;
import com.hxx.gym.training.service.TrainingPlanService;
import com.hxx.gym.common.aop.Log;
import com.hxx.gym.common.aop.DistributedLock;
import com.hxx.gym.common.cache.RedisCacheUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TrainingPlanServiceImpl implements TrainingPlanService {

    @Autowired
    private TrainingPlanMapper trainingPlanMapper;

    @Autowired(required = false)
    private RedisCacheUtil cacheUtil;

    @Autowired(required = false)
    private TrainingMessageProducer mqProducer;

    private static final String CACHE_PLAN = "training:plan:";
    private static final String CACHE_PLANS_USER = "training:plans:user:";
    private static final long CACHE_TTL_MINUTES = 30;

    // ==================== 写操作：Cache Aside + MQ ====================

    @Log("Create training plan")
    @DistributedLock(key = "'plan:user:' + #plan.userId", waitTime = 3, leaseTime = 10)
    @Override
    public void addPlan(TrainingPlan plan) {
        plan.setCreateTime(new Date());
        plan.setUpdateTime(new Date());
        // 1. 写DB
        trainingPlanMapper.insert(plan);
        // 2. 删除用户计划列表缓存（Cache Aside：先更新DB再删缓存）
        evictCache(CACHE_PLANS_USER + plan.getUserId());
        // 3. 发送MQ消息（异步通知其他服务）
        sendMq(() -> mqProducer.sendPlanGeneratedMessage(plan.getId(), plan.getUserId()));
        // 4. 将新plan加入布隆过滤器
        addToBloom(CACHE_PLAN + plan.getId());
    }

    @Log("Update training plan")
    @Override
    public void updatePlan(TrainingPlan plan) {
        plan.setUpdateTime(new Date());
        // 1. 更新DB
        trainingPlanMapper.updateById(plan);
        // 2. 删除缓存（Cache Aside）
        evictCache(CACHE_PLAN + plan.getId());
        evictCache(CACHE_PLANS_USER + plan.getUserId());
        // 3. 发送MQ消息
        sendMq(() -> mqProducer.sendPlanUpdatedMessage(plan.getId(), plan.getUserId()));
    }

    @Log("Delete training plan")
    @Override
    public void deletePlan(Long id) {
        // 先查出来以便获取userId和发MQ
        TrainingPlan plan = trainingPlanMapper.selectById(id);
        if (plan == null) return;
        // 1. 删除DB
        trainingPlanMapper.deleteById(id);
        // 2. 删除缓存
        evictCache(CACHE_PLAN + id);
        evictCache(CACHE_PLANS_USER + plan.getUserId());
        // 3. 发送MQ消息
        sendMq(() -> mqProducer.sendPlanDeletedMessage(id, plan.getUserId()));
    }

    // ==================== 读操作：防穿透 + 防击穿 + 防雪崩 ====================

    @Override
    public List<TrainingPlan> getPlansByUser(Long userId) {
        String cacheKey = CACHE_PLANS_USER + userId;
        if (cacheUtil != null) {
            // 使用安全查询（布隆过滤器 + 互斥锁 + 随机TTL）
            return cacheUtil.queryWithSafe(cacheKey, cacheKey, List.class,
                    () -> trainingPlanMapper.findByUserId(userId), CACHE_TTL_MINUTES);
        }
        return trainingPlanMapper.findByUserId(userId);
    }

    @Override
    public TrainingPlan getPlanById(Long id) {
        String cacheKey = CACHE_PLAN + id;
        if (cacheUtil != null) {
            return cacheUtil.queryWithSafe(cacheKey, cacheKey, TrainingPlan.class,
                    () -> trainingPlanMapper.selectById(id), CACHE_TTL_MINUTES);
        }
        return trainingPlanMapper.selectById(id);
    }

    @Override
    public TrainingPlan getCurrentPlan(Long userId) {
        String cacheKey = CACHE_PLANS_USER + userId + ":current";
        if (cacheUtil != null) {
            return cacheUtil.queryWithSafe(cacheKey, cacheKey, TrainingPlan.class,
                    () -> trainingPlanMapper.findCurrentByUserId(userId), CACHE_TTL_MINUTES);
        }
        return trainingPlanMapper.findCurrentByUserId(userId);
    }

    @Override
    public int calculateCurrentDay(TrainingPlan plan) {
        if (plan == null || plan.getCreateTime() == null) return 1;
        long diff = new Date().getTime() - plan.getCreateTime().getTime();
        int days = (int) (diff / (1000 * 60 * 60 * 24)) + 1;
        int totalDays = plan.getWeekCount() != null ? plan.getWeekCount() * 7 : 28;
        return Math.max(((days - 1) % totalDays) + 1, 1);
    }

    // ==================== 查询（不缓存） ====================

    @Override
    public List<TrainingPlan> searchPlans(Long userId, String keyword) {
        // 搜索不缓存，直接查DB
        return trainingPlanMapper.searchByUserIdAndKeyword(userId, keyword);
    }

    @Override
    public List<TrainingPlan> getPlansByTrainer(Long trainerId) {
        // 教练看到的计划列表实时性要求高，不缓存
        return trainingPlanMapper.findByTrainerId(trainerId);
    }

    @Override
    public List<TrainingPlan> searchPlansByTrainer(Long trainerId, String keyword) {
        return trainingPlanMapper.searchByTrainerIdAndKeyword(trainerId, keyword);
    }

    // ==================== 内部辅助 ====================

    private void evictCache(String key) {
        if (cacheUtil != null) {
            cacheUtil.evictCache(key);
        }
    }

    private void addToBloom(String key) {
        if (cacheUtil != null) {
            cacheUtil.addToBloom(key);
        }
    }

    private void sendMq(Runnable task) {
        if (mqProducer != null) {
            try {
                task.run();
            } catch (Exception e) {
                // MQ发送失败不影响主流程
                System.err.println("MQ send failed: " + e.getMessage());
            }
        }
    }
}
