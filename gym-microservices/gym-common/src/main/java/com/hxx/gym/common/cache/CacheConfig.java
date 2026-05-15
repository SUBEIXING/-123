package com.hxx.gym.common.cache;

import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class CacheConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.afterPropertiesSet();
        return template;
    }

    /**
     * 布隆过滤器Bean — 全局共享
     */
    @Bean
    public RBloomFilter<String> cacheBloomFilter(RedissonClient redissonClient) {
        RBloomFilter<String> bloomFilter = redissonClient.getBloomFilter("cache:bloom");
        // 预计100万条数据，误判率0.01%
        bloomFilter.tryInit(1_000_000L, 0.0001);
        return bloomFilter;
    }

    /**
     * Redis缓存工具Bean
     */
    @Bean
    public RedisCacheUtil redisCacheUtil(RedisTemplate<String, Object> redisTemplate,
                                          RedissonClient redissonClient,
                                          RBloomFilter<String> bloomFilter) {
        return new RedisCacheUtil(redisTemplate, redissonClient, bloomFilter);
    }
}
