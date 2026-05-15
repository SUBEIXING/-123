package com.hxx.gym.training.config;

import com.hxx.gym.common.mq.MqConstants;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public TopicExchange trainingExchange() {
        return new TopicExchange(MqConstants.EXCHANGE_TRAINING, true, false);
    }

    @Bean
    public Queue trainingPlanGeneratedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_TRAINING_PLAN_GENERATED).build();
    }

    @Bean
    public Binding bindTrainingPlanGenerated() {
        return BindingBuilder.bind(trainingPlanGeneratedQueue())
                .to(trainingExchange()).with(MqConstants.ROUTING_TRAINING_PLAN_GENERATED);
    }

    @Bean
    public Queue trainingPlanUpdatedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_TRAINING_PLAN_UPDATED).build();
    }

    @Bean
    public Binding bindTrainingPlanUpdated() {
        return BindingBuilder.bind(trainingPlanUpdatedQueue())
                .to(trainingExchange()).with(MqConstants.ROUTING_TRAINING_PLAN_UPDATED);
    }

    @Bean
    public Queue trainingPlanDeletedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_TRAINING_PLAN_DELETED).build();
    }

    @Bean
    public Binding bindTrainingPlanDeleted() {
        return BindingBuilder.bind(trainingPlanDeletedQueue())
                .to(trainingExchange()).with(MqConstants.ROUTING_TRAINING_PLAN_DELETED);
    }

    @Bean
    public Queue trainingRecordCreatedQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_TRAINING_RECORD_CREATED).build();
    }

    @Bean
    public Binding bindTrainingRecordCreated() {
        return BindingBuilder.bind(trainingRecordCreatedQueue())
                .to(trainingExchange()).with(MqConstants.ROUTING_TRAINING_RECORD_CREATED);
    }
}
