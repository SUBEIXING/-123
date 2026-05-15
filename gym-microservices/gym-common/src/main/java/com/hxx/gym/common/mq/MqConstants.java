package com.hxx.gym.common.mq;

/**
 * MQ常量 — 交换机、队列、路由键
 *
 * 设计原则：
 * 1. 每个业务域一个交换机（Topic模式）
 * 2. 队列名与路由键一致，便于追溯
 * 3. 缓存同步使用独立队列，保证最终一致性
 */
public class MqConstants {

    // ==================== 交换机 ====================
    public static final String EXCHANGE_TRAINING = "gym.training.exchange";
    public static final String EXCHANGE_DIET = "gym.diet.exchange";
    public static final String EXCHANGE_USER = "gym.user.exchange";
    public static final String EXCHANGE_NOTIFICATION = "gym.notification.exchange";
    public static final String EXCHANGE_CACHE_SYNC = "gym.cache.sync.exchange";  // 缓存同步专用

    // ==================== 训练域队列/路由 ====================
    public static final String QUEUE_TRAINING_PLAN_GENERATED = "training.plan.generated";
    public static final String ROUTING_TRAINING_PLAN_GENERATED = "training.plan.generated";

    public static final String QUEUE_TRAINING_RECORD_CREATED = "training.record.created";
    public static final String ROUTING_TRAINING_RECORD_CREATED = "training.record.created";

    public static final String QUEUE_TRAINING_PLAN_UPDATED = "training.plan.updated";
    public static final String ROUTING_TRAINING_PLAN_UPDATED = "training.plan.updated";

    public static final String QUEUE_TRAINING_PLAN_DELETED = "training.plan.deleted";
    public static final String ROUTING_TRAINING_PLAN_DELETED = "training.plan.deleted";

    // ==================== 饮食域队列/路由 ====================
    public static final String QUEUE_DIET_ADVICE_GENERATED = "diet.advice.generated";
    public static final String ROUTING_DIET_ADVICE_GENERATED = "diet.advice.generated";

    public static final String QUEUE_DIET_RECORD_CREATED = "diet.record.created";
    public static final String ROUTING_DIET_RECORD_CREATED = "diet.record.created";

    public static final String QUEUE_DIET_ANALYSIS_COMPLETED = "diet.analysis.completed";
    public static final String ROUTING_DIET_ANALYSIS_COMPLETED = "diet.analysis.completed";

    // ==================== 用户域队列/路由 ====================
    public static final String QUEUE_USER_ACHIEVEMENT_UNLOCKED = "user.achievement.unlocked";
    public static final String ROUTING_USER_ACHIEVEMENT_UNLOCKED = "user.achievement.unlocked";

    public static final String QUEUE_USER_BODY_DATA_UPDATED = "user.body.data.updated";
    public static final String ROUTING_USER_BODY_DATA_UPDATED = "user.body.data.updated";

    public static final String QUEUE_USER_FITNESS_GOAL_UPDATED = "user.fitness.goal.updated";
    public static final String ROUTING_USER_FITNESS_GOAL_UPDATED = "user.fitness.goal.updated";

    public static final String QUEUE_USER_PROFILE_UPDATED = "user.profile.updated";
    public static final String ROUTING_USER_PROFILE_UPDATED = "user.profile.updated";

    // ==================== 通知域队列/路由 ====================
    public static final String QUEUE_NOTIFICATION_SEND = "notification.send";
    public static final String ROUTING_NOTIFICATION_SEND = "notification.send";

    public static final String QUEUE_NOTIFICATION_ACHIEVEMENT = "notification.achievement";
    public static final String ROUTING_NOTIFICATION_ACHIEVEMENT = "notification.achievement";

    // ==================== 缓存同步队列/路由 ====================
    public static final String QUEUE_CACHE_INVALIDATE = "cache.invalidate";
    public static final String ROUTING_CACHE_INVALIDATE = "cache.invalidate";

    public static final String QUEUE_CACHE_REFRESH = "cache.refresh";
    public static final String ROUTING_CACHE_REFRESH = "cache.refresh";
}
