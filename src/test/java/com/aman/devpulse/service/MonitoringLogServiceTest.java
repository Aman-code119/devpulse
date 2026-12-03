package com.aman.devpulse.service;

import com.aman.devpulse.DTO.MonitoringLogResponseDTO;
import com.aman.devpulse.DTO.StatusSuggestionDTO;
import com.aman.devpulse.ENUM.AlertStatus;
import com.aman.devpulse.ENUM.ApiStatus;
import com.aman.devpulse.Entity.Alert;
import com.aman.devpulse.Entity.MonitoringApi;
import com.aman.devpulse.Entity.MonitoringLog;
import com.aman.devpulse.Entity.User;
import com.aman.devpulse.Repository.AlertRepository;
import com.aman.devpulse.Repository.MonitoringApiRepository;
import com.aman.devpulse.Repository.MonitoringLogRepository;
import com.aman.devpulse.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MonitoringLogServiceTest {

    @InjectMocks
    private MonitoringLogService monitoringLogService;

    @Mock
    private RabbitMQProducerService rabbitMQProducerService;

    @Mock
    private MonitoringLogRepository monitoringLogRepository;

    @Mock
    private MonitoringApiRepository monitoringApiRepository;

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WebClient webClient;

    @Mock
    private StatusSuggestionService suggestionService;

    @Test
    void shouldSaveLogSuccessfully() {

        MonitoringApi api =
                new MonitoringApi();

        api.setApiName("Google");

        MonitoringLog savedLog =
                new MonitoringLog();

        when(
                monitoringLogRepository.save(
                        any(MonitoringLog.class)
                )
        ).thenReturn(savedLog);

        MonitoringLog result =
                monitoringLogService.saveLog(
                        api,
                        200,
                        100L,
                        ApiStatus.UP
                );

        assertNotNull(result);

        verify(monitoringLogRepository)
                .save(any());
    }

    @Test
    void shouldCreateAlertWhenNoOpenAlertExists() {

        MonitoringApi api =
                new MonitoringApi();

        api.setId(1L);

        api.setApiName("Google");

        when(
                alertRepository
                        .findByApiAndStatus(
                                api,
                                AlertStatus.OPEN
                        )
        ).thenReturn(null);

        monitoringLogService
                .handleDownAlert(
                        api,
                        500
                );

        verify(alertRepository)
                .save(any(Alert.class));

        verify(rabbitMQProducerService)
                .sendMessage(any());
    }

    @Test
    void shouldNotCreateDuplicateAlert() {

        MonitoringApi api =
                new MonitoringApi();

        Alert existing =
                new Alert();

        when(
                alertRepository
                        .findByApiAndStatus(
                                api,
                                AlertStatus.OPEN
                        )
        ).thenReturn(existing);

        monitoringLogService
                .handleDownAlert(
                        api,
                        500
                );

        verify(alertRepository, never())
                .save(any(Alert.class));
    }

    @Test
    void shouldReturnHistoryLogs() {

        MonitoringApi api =
                new MonitoringApi();

        api.setId(1L);

        User owner =
                new User();

        owner.setId(1L);

        api.setUser(owner);

        MonitoringLog log =
                new MonitoringLog();

        log.setId(1L);

        log.setStatusCode(500);

        log.setStatus(ApiStatus.DOWN);

        User current =
                new User();

        current.setId(1L);

        MonitoringLogService spyService =
                spy(monitoringLogService);

        doReturn(current)
                .when(spyService)
                .getCurrentUser();

        when(
                monitoringApiRepository.findById(1L)
        ).thenReturn(
                Optional.of(api)
        );

        when(
                monitoringLogRepository
                        .findByApiId(1L)
        ).thenReturn(
                List.of(log)
        );

        StatusSuggestionDTO dto =
                new StatusSuggestionDTO();

        dto.setReason("Server Error");

        dto.setSuggestion("Check Server");

        when(
                suggestionService.getInsight(
                        500
                )
        ).thenReturn(dto);

        List<MonitoringLogResponseDTO> result =
                spyService.historyLog(1L);

        assertEquals(
                1,
                result.size()
        );
    }

    @Test
    void shouldReturnCurrentLog() {

        MonitoringLog log =
                new MonitoringLog();

        log.setStatusCode(200);

        log.setStatus(ApiStatus.UP);

        MonitoringApi api =
                new MonitoringApi();

        User owner =
                new User();

        owner.setId(1L);

        api.setUser(owner);

        User current =
                new User();

        current.setId(1L);

        MonitoringLogService spyService =
                spy(monitoringLogService);

        doReturn(current)
                .when(spyService)
                .getCurrentUser();

        when(
                monitoringApiRepository.findById(1L)
        ).thenReturn(
                Optional.of(api)
        );

        when(
                monitoringLogRepository
                        .findTopByApiIdOrderByCreatedAtDesc(
                                1L
                        )
        ).thenReturn(log);

        StatusSuggestionDTO dto =
                new StatusSuggestionDTO();

        when(
                suggestionService
                        .getInsight(200)
        ).thenReturn(dto);

        MonitoringLogResponseDTO result =
                spyService.getCurrentLog(1L);

        assertNotNull(result);
    }
}
