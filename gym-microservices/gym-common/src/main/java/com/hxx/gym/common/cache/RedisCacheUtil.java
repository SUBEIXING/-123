package com.hxx.gym.common.cache;

import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redis缓存工具类 — 防穿透、防击穿、防雪崩、双写一致性
 *
 * 防穿透: 布隆过滤器 + 空值缓存
 * 防击穿: Redisson互斥锁 + 热点key逻辑过期（可扩展）
 * 防雪崩: 随机TTL（基础TTL ± 随机偏移）
 */
public class RedisCacheUtil {
    private static final Logger log = LoggerFactory.getLogger(RedisCacheUtil.class);

    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final RBloomFilter<String> bloomFilter;

    private static final String LOCK_PREFIX = "cache:lock:";
    private static final long DEFAULT_LOCK_WAIT = 3;
    private static final long DEFAULT_LOCK_LEASE = 10;
    private static final long DEFAULT_NULL_TTL = 60;        // 空值缓存60秒
    private static final long DEFAULT_TTL = 30;              // 默认30分钟
    private static final double TTL_JITTER = 0.2;            // TTL随机偏移±20%

    public RedisCacheUtil(RedisTemplate<String, Object> redisTemplate,
                          RedissonClient redissonClient,
                          RBloomFilter<String> bloomFilter) {
        this.redisTemplate = redisTemplate;
        this.redissonClient = redissonClient;
        this.bloomFilter = bloomFilter;
    }

    // ==================== 防穿透：布隆过滤器 ====================

    /**
     * 初始化布隆过滤器
     */
    public void initBloomFilter(String name, long expectedInsertions, double falseProbability) {
        try {
            bloomFilter.tryInit(expectedInsertions, falseProbability);
        } catch (Exception e) {
            log.warn("Bloom filter already initialized: {}", name);
        }
    }

    /**
     * 添加key到布隆过滤器
     */
    public void addToBloom(String key) {
        bloomFilter.add(key);
    }

    /**
     * 批量添加到布隆过滤器
     */
    public void addAllToBloom(Collection<String> keys) {
        keys.forEach(bloomFilter::add);
    }

    /**
     * 检查布隆过滤器是否可能存在
     * true — 可能存在；false — 一定不存在
     */
    public boolean mightExist(String key) {
        return bloomFilter.contains(key);
    }

    // ==================== 防击穿 + 防穿透 + 防雪崩：统一查询方法 ====================

    /**
     * 安全查询缓存（推荐使用）
     * 1. 布隆过滤器预判 → 不存在直接返回null（防穿透）
     * 2. 查缓存 → 命中返回
     * 3. 互斥锁 + 查DB → 回写缓存（防击穿）
     * 4. 随机TTL（防雪崩）
     *
     * @param cacheKey   缓存key
     * @param bloomKey   布隆过滤器key（通常与cacheKey相同）
     * @param type       返回值类型
     * @param dbSupplier DB查询函数
     * @param ttlMinutes 缓存过期时间（分钟）
     * @param <T>        泛型
     */
    public <T> T queryWithSafe(String cacheKey, String bloomKey, Class<T> type,
                                Supplier<T> dbSupplier, long ttlMinutes) {
        // [1] 布隆过滤器预判：不在则跳过缓存直接查DB，不能硬拦截
        if (!mightExist(bloomKey)) {
            log.debug("Bloom filter miss, fallback to DB: {}", bloomKey);
            T dbResult = dbSupplier.get();
            if (dbResult != null) {
                setWithRandomTTL(cacheKey, dbResult, ttlMinutes);
                addToBloom(bloomKey);
            } else {
                redisTemplate.opsForValue().set(cacheKey, new NullValue(), randomTTL(DEFAULT_NULL_TTL), TimeUnit.SECONDS);
            }
            return dbResult;
        }

        // [2] 查询Redis缓存
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            // 检查是否为空值标记（防穿透的另一种手段）
            if (cached instanceof NullValue) {
                log.debug("Cache null value: {}", cacheKey);
                return null;
            }
            log.debug("Cache hit: {}", cacheKey);
            return type.cast(cached);
        }

        // [3] 缓存未命中，加互斥锁查DB（防击穿）
        String lockKey = LOCK_PREFIX + cacheKey;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(DEFAULT_LOCK_WAIT, DEFAULT_LOCK_LEASE, TimeUnit.SECONDS);
            if (!acquired) {
                // 获取锁失败，短暂等待后重试查缓存
                Thread.sleep(100);
                cached = redisTemplate.opsForValue().get(cacheKey);
                if (cached != null) {
                    return cached instanceof NullValue ? null : type.cast(cached);
                }
                log.warn("Failed to acquire cache lock: {}", lockKey);
                // 直接查DB降级
                T dbResult = dbSupplier.get();
                setWithRandomTTL(cacheKey, dbResult, ttlMinutes);
                return dbResult;
            }

            // Double Check：拿到锁后再查一次缓存
            cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return cached instanceof NullValue ? null : type.cast(cached);
            }

            // [4] 查DB
            T dbResult = dbSupplier.get();
            if (dbResult != null) {
                setWithRandomTTL(cacheKey, dbResult, ttlMinutes);
                addToBloom(bloomKey);
            } else {
                // 缓存空值防止穿透（短期）
                redisTemplate.opsForValue().set(cacheKey, new NullValue(), randomTTL(DEFAULT_NULL_TTL), TimeUnit.SECONDS);
            }
            return dbResult;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            // 降级：直接查DB
            return dbSupplier.get();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    // ==================== 双写一致性 ====================

    /**
     * 更新数据 — 先更新DB，再删除缓存（Cache Aside Pattern）
     * 调用方先更新DB，再调用此方法删除缓存
     */
    public void evictCache(String cacheKey) {
        try {
            redisTemplate.delete(cacheKey);
            log.debug("Cache evicted: {}", cacheKey);
        } catch (Exception e) {
            log.error("Failed to evict cache: {}", cacheKey, e);
        }
    }

    /**
     * 批量删除缓存
     */
    public void evictCaches(Collection<String> cacheKeys) {
        try {
            redisTemplate.delete(cacheKeys);
            log.debug("Caches evicted: {}", cacheKeys);
        } catch (Exception e) {
            log.error("Failed to evict caches", e);
        }
    }

    /**
     * 延迟双删：先删缓存 → 更新DB → 延迟再删缓存
     *
     * @param cacheKey     缓存key
     * @param dbUpdateTask DB更新操作
     * @param delayMs      延迟毫秒数（建议500-1000）
     */
    public void delayedDoubleDelete(String cacheKey, Runnable dbUpdateTask, long delayMs) {
        // 第一次删除
        evictCache(cacheKey);

        // 更新DB
        dbUpdateTask.run();

        // 延迟第二次删除
        new Thread(() -> {
            try {
                Thread.sleep(delayMs);
                evictCache(cacheKey);
                log.debug("Delayed double delete: {}", cacheKey);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    /**
     * 基于Lua脚本的原子性缓存更新（写入缓存时使用）
     * 确保缓存写入操作的原子性
     */
    public boolean setWithNX(String key, Object value, long ttlMinutes) {
        String script = "if redis.call('SETNX', KEYS[1], ARGV[1]) == 1 then " +
                        "redis.call('EXPIRE', KEYS[1], ARGV[2]) " +
                        "return 1 else return 0 end";
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(script, Long.class);
        Long result = redisTemplate.execute(redisScript,
                Collections.singletonList(key),
                value, String.valueOf(ttlMinutes * 60));
        return result != null && result == 1L;
    }

    // ==================== 基础缓存操作 ====================

    /**
     * 设置缓存（带随机TTL防雪崩）
     */
    public void setWithRandomTTL(String key, Object value, long ttlMinutes) {
        redisTemplate.opsForValue().set(key, value, randomTTL(ttlMinutes), TimeUnit.MINUTES);
    }

    /**
     * 直接设置缓存（指定TTL）
     */
    public void set(String key, Object value, long ttl, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, ttl, unit);
    }

    /**
     * 获取缓存
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null || value instanceof NullValue) {
            return null;
        }
        return type.cast(value);
    }

    /**
     * 删除缓存
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    /**
     * 判断缓存是否存在
     */
    public boolean exists(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    // ==================== 内部方法 ====================

    /**
     * 生成随机TTL（防雪崩）
     * 在 baseTTL ± jitter 范围内随机
     */
    private long randomTTL(long baseMinutes) {
        double jitter = baseMinutes * TTL_JITTER;
        long delta = (long) (Math.random() * jitter * 2 - jitter);
        return Math.max(1, baseMinutes + delta);
    }

    /**
     * 空值标记（防穿透）
     */
    static class NullValue implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
    }
}
