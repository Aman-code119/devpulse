package com.aman.devpulse.Schedular;

import com.aman.devpulse.service.MonitoringLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class MonitoringSchedule {
    @Autowired
    private MonitoringLogService monitoringLogService;

    @Scheduled(fixedRate = 60000)  // ya hr 60sec bad chalaga
    public void runMonitor()
    {
        monitoringLogService.monitorAllLogs();
        System.out.println("Monitoring Trigger: "+ LocalDateTime.now());
    }
}
