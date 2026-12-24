package com.example.task_service.configuration;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Qualifier;

@Configuration
public class MqRabbitConfiguration {

    @Bean
    public TopicExchange taskExchange() {
        return new TopicExchange("task.exchange", true, false);
    }

    @Bean
    public Queue taskCreatedQueue() {
        return new Queue("task.created.queue", true);
    }

    @Bean
    public Queue taskChangeStatusQueue() {
        return new Queue("task.changestatus.queue", true);
    }

    @Bean
    public Binding taskCreatedBinding(
            @Qualifier("taskCreatedQueue") Queue taskQueue,
            TopicExchange taskExchange) {

        return BindingBuilder
                .bind(taskQueue)
                .to(taskExchange)
                .with("task.created");
    }
    @Bean
    public Binding taskChangeStatusBinding(
            @Qualifier("taskChangeStatusQueue") Queue taskQueue,
            TopicExchange taskExchange) {

        return BindingBuilder
                .bind(taskQueue)
                .to(taskExchange)
                .with("task.changestatus");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
