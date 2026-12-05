package com.aman.devpulse.Schedular;

import com.aman.devpulse.Repository.MonitoringLogRepository;
import com.aman.devpulse.service.MonitoringLogService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class MonitoringSchedule {
    @Autowired
    private MonitoringLogService monitoringLogService;

    @Autowired
    private MonitoringLogRepository monitoringLogRepository;

    @Scheduled(fixedRate = 60000)  // ya hr 60sec bad chalaga
    public void runMonitor()
    {
        monitoringLogService.monitorAllLogs();
        System.out.println("Monitoring Trigger: "+ LocalDateTime.now());
    }

    //har raat 2 baje 7 din se purane logs delete ho jayenge
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanOldLogs() {
        monitoringLogRepository.deleteByCreatedAtBefore(LocalDateTime.now().minusDays(7));
    }
}
