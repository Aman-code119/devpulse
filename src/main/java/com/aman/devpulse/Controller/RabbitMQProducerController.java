package com.aman.devpulse.Controller;

import com.aman.devpulse.DTO.EmailMessageDTO;
import com.aman.devpulse.Service.RabbitMQProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rabbit")
public class RabbitMQProducerController {

    @Autowired
    private RabbitMQProducerService producerService;

    @GetMapping("/test")
    public String test()
    {
        producerService.sendMessage( new EmailMessageDTO(
                1L,
                500,
                "DOWN"
        )
        );
        return "message sent";
    }
}
