package com.hxx.gym.diet.config;

import com.hxx.gym.common.mq.MqConstants;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {
    @Bean
    public TopicExchange dietExchange() {
        return new TopicExchange(MqConstants.EXCHANGE_DIET);
    }

    @Bean
    public Queue dietAdviceGeneratedQueue() {
        return new Queue(MqConstants.QUEUE_DIET_ADVICE_GENERATED, true);
    }

    @Bean
    public Binding bindDietAdviceGenerated() {
        return BindingBuilder.bind(dietAdviceGeneratedQueue())
                .to(dietExchange())
                .with(MqConstants.ROUTING_DIET_ADVICE_GENERATED);
    }

    @Bean
    public Queue dietRecordCreatedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_DIET_RECORD_CREATED).build();
    }

    @Bean
    public Binding bindDietRecordCreated() {
        return BindingBuilder.bind(dietRecordCreatedQueue())
                .to(dietExchange())
                .with(MqConstants.ROUTING_DIET_RECORD_CREATED);
    }

    @Bean
    public Queue dietAnalysisCompletedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_DIET_ANALYSIS_COMPLETED).build();
    }

    @Bean
    public Binding bindDietAnalysisCompleted() {
        return BindingBuilder.bind(dietAnalysisCompletedQueue())
                .to(dietExchange())
                .with(MqConstants.ROUTING_DIET_ANALYSIS_COMPLETED);
    }
}
