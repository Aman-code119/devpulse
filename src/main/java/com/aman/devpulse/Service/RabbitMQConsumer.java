package com.aman.devpulse.Service;

import com.aman.devpulse.CustomMetrix.MetricService;
import com.aman.devpulse.DTO.EmailMessageDTO;
import com.aman.devpulse.Entity.MonitoringApi;
import com.aman.devpulse.Repository.MonitoringApiRepository;
import com.aman.devpulse.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RabbitMQConsumer {

    @Autowired
    private EmailService emailService;

    @Autowired
    private MetricService metricService;
    @Autowired
    private MonitoringApiRepository monitoringApiRepository;

    @RabbitListener(queues= RabbitMqConfig.QUEUE_NAME)
    public void consume(EmailMessageDTO dto)
    {
        System.out.println("MESSAGE RECEIVED : "+ dto.getType());

        try {
            Optional<MonitoringApi> apiOptional = monitoringApiRepository.findById(dto.getApiId());

            if (apiOptional.isEmpty()) {
                System.out.println(
                        "API NOT FOUND : "
                                + dto.getApiId()
                );
                return;
            }
            MonitoringApi api = apiOptional.get();

            if (dto.getType().equals("DOWN")) {
                System.out.println("DOWN MESSAGE");
                emailService.sendMail(api, dto.getStatusCode());
                metricService.incrementDownEmailCount();
            } else {
                System.out.println("UP MESSAGE");
                emailService.sendResolveMail(api);
                metricService.incrementRecoveryEmailCount();
            }
        }catch(Exception ex)
        {
            ex.printStackTrace();
        }
    }
}
