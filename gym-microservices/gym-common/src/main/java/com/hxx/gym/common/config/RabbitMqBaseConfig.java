package com.hxx.gym.common.config;

import com.hxx.gym.common.mq.MqConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ基础配置 — 声明缓存同步相关的交换机、队列、绑定
 * 各业务服务需在自己的Config中声明业务相关的队列/绑定
 */
@Configuration
public class RabbitMqBaseConfig {

    // ==================== 消息转换器 ====================
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // ==================== 缓存同步交换机 + 队列 ====================
    @Bean
    public TopicExchange cacheSyncExchange() {
        return new TopicExchange(MqConstants.EXCHANGE_CACHE_SYNC, true, false);
    }

    @Bean
    public Queue cacheInvalidateQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_CACHE_INVALIDATE).build();
    }

    @Bean
    public Binding cacheInvalidateBinding() {
        return BindingBuilder.bind(cacheInvalidateQueue())
                .to(cacheSyncExchange())
                .with(MqConstants.ROUTING_CACHE_INVALIDATE);
    }

    @Bean
    public Queue cacheRefreshQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_CACHE_REFRESH).build();
    }

    @Bean
    public Binding cacheRefreshBinding() {
        return BindingBuilder.bind(cacheRefreshQueue())
                .to(cacheSyncExchange())
                .with(MqConstants.ROUTING_CACHE_REFRESH);
    }

    // ==================== 通知交换机 + 队列 ====================
    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(MqConstants.EXCHANGE_NOTIFICATION, true, false);
    }

    @Bean
    public Queue notificationSendQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_NOTIFICATION_SEND).build();
    }

    @Bean
    public Binding notificationSendBinding() {
        return BindingBuilder.bind(notificationSendQueue())
                .to(notificationExchange())
                .with(MqConstants.ROUTING_NOTIFICATION_SEND);
    }

    @Bean
    public Queue notificationAchievementQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_NOTIFICATION_ACHIEVEMENT).build();
    }

    @Bean
    public Binding notificationAchievementBinding() {
        return BindingBuilder.bind(notificationAchievementQueue())
                .to(notificationExchange())
                .with(MqConstants.ROUTING_NOTIFICATION_ACHIEVEMENT);
    }
}
