package com.aman.devpulse.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMqConfig {

    //variable h ya
    public static final String QUEUE_NAME = "email_queue";

    @Bean
    public Queue queue() {
        return new Queue(QUEUE_NAME);
    }
}