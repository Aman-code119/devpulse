package com.aman.devpulse.CustomMetrix;

import com.aman.devpulse.ENUM.AlertStatus;
import com.aman.devpulse.ENUM.ApiStatus;
import com.aman.devpulse.Repository.AlertRepository;
import com.aman.devpulse.Repository.MonitoringApiRepository;
import com.aman.devpulse.Repository.MonitoringLogRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MetricService {

    @Autowired
    private MonitoringLogRepository monitoringLogRepository;

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private MonitoringApiRepository monitoringApiRepository;

    @Autowired
    private MeterRegistry meterRegistry;

    private Counter downEmailCounter;
    private Counter recoveryEmailCounter;

    @PostConstruct  //ya annotation khata h ki phala all dependency inject kro phir ya method execute hoga.
    public void registerMetrics()
    {
        Gauge.builder(
                "devpulse_total_apis",
                monitoringApiRepository,
                repo->repo.count()
        )
                .description("Total APIs Registered in Devpulse")
                .register(meterRegistry);

        Gauge.builder(
                "devpulse_up_apis",
                monitoringApiRepository,
                repo->repo.countByCurrentStatus(ApiStatus.UP)
        )
                .description("Currently Healthy APIs")
                .register(meterRegistry);

        Gauge.builder(
                        "devpulse_down_apis",
                        monitoringApiRepository,
                        repo -> repo.countByCurrentStatus(ApiStatus.DOWN)
                )
                .description("Currently down APIs")
                .register(meterRegistry);


        Gauge.builder(
                        "open_alerts",
                        alertRepository,
                        repo -> repo.countByStatus(
                                AlertStatus.OPEN
                        )
                )
                .description(
                        "Current Open Alerts"
                )
                .register(meterRegistry);

        Gauge.builder(
                        "devpulse_resolved_alerts",
                        alertRepository,
                        repo -> repo.countByStatus(
                                AlertStatus.RESOLVED
                        )
                )
                .description(
                        "Current Resolved Alerts"
                )
                .register(meterRegistry);


        Gauge.builder(
                        "devpulse_monitoring_logs_count",
                        monitoringLogRepository,
                        repo -> repo.count()
                )
                .description(
                        "Total Monitoring Logs Generated"
                )
                .register(meterRegistry);

        Gauge.builder(
                        "devpulse_avg_response_time_ms",
                        monitoringLogRepository,
                        repo ->
                        {
                            Double avg =
                                    repo.findAverageResponseTime();

                            return avg == null
                                    ? 0
                                    : avg;
                        }
                )
                .description(
                        "Average API Response Time"
                )
                .register(meterRegistry);

        downEmailCounter =
                Counter.builder(
                                "devpulse_down_emails_sent_total"
                        )
                        .description(
                                "Total DOWN alert emails sent"
                        )
                        .register(meterRegistry);

        recoveryEmailCounter =
                Counter.builder(
                                "devpulse_recovery_emails_sent_total"
                        )
                        .description(
                                "Total recovery emails sent"
                        )
                        .register(meterRegistry);
    }

    public void incrementDownEmailCount()
    {
        downEmailCounter.increment();
    }

    public void incrementRecoveryEmailCount()
    {
        recoveryEmailCounter.increment();
    }
}
