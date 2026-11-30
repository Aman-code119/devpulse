package com.aman.devpulse.Service;

import com.aman.devpulse.DTO.EmailMessageDTO;
import com.aman.devpulse.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQProducerService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendMessage(EmailMessageDTO message)
    {
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.QUEUE_NAME,
                message
        );
    }
}
