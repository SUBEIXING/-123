package com.hxx.gym.user.config;

import com.hxx.gym.common.mq.MqConstants;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public TopicExchange userExchange() {
        return new TopicExchange(MqConstants.EXCHANGE_USER, true, false);
    }

    @Bean
    public Queue userAchievementUnlockedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_USER_ACHIEVEMENT_UNLOCKED).build();
    }

    @Bean
    public Binding bindUserAchievementUnlocked() {
        return BindingBuilder.bind(userAchievementUnlockedQueue())
                .to(userExchange()).with(MqConstants.ROUTING_USER_ACHIEVEMENT_UNLOCKED);
    }

    @Bean
    public Queue bodyDataUpdatedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_USER_BODY_DATA_UPDATED).build();
    }

    @Bean
    public Binding bindBodyDataUpdated() {
        return BindingBuilder.bind(bodyDataUpdatedQueue())
                .to(userExchange()).with(MqConstants.ROUTING_USER_BODY_DATA_UPDATED);
    }

    @Bean
    public Queue fitnessGoalUpdatedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_USER_FITNESS_GOAL_UPDATED).build();
    }

    @Bean
    public Binding bindFitnessGoalUpdated() {
        return BindingBuilder.bind(fitnessGoalUpdatedQueue())
                .to(userExchange()).with(MqConstants.ROUTING_USER_FITNESS_GOAL_UPDATED);
    }

    @Bean
    public Queue profileUpdatedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_USER_PROFILE_UPDATED).build();
    }

    @Bean
    public Binding bindProfileUpdated() {
        return BindingBuilder.bind(profileUpdatedQueue())
                .to(userExchange()).with(MqConstants.ROUTING_USER_PROFILE_UPDATED);
    }
}
