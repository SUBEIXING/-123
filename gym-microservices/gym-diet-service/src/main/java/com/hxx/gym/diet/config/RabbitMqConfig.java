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
}
