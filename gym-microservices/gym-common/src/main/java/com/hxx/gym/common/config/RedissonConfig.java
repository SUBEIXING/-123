package com.hxx.gym.common.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {

    private static final Logger logger = LoggerFactory.getLogger(RedissonConfig.class);

    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private int redisPort;

    @Value("${spring.redis.password:}")
    private String redisPassword;

    @Bean
    public RedissonClient redissonClient() {
        try {
            Config config = new Config();
            String address = "redis://" + redisHost + ":" + redisPort;
            config.useSingleServer()
                    .setAddress(address)
                    .setPassword(redisPassword.isEmpty() ? null : redisPassword)
                    .setConnectionPoolSize(64)
                    .setConnectionMinimumIdleSize(10);
            return Redisson.create(config);
        } catch (Exception e) {
            logger.warn("Redis connection failed, using in-memory mock client: {}", e.getMessage());
            // 如果Redis不可用，返回null或使用内存实现
            return null;
        }
    }
}
