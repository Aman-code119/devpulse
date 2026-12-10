package com.aman.devpulse.service;

import com.aman.devpulse.CustomException.ApiIdNotFoundException;
import com.aman.devpulse.CustomException.UserNotFoundException;
import com.aman.devpulse.DTO.MonitoringApiRequestDTO;
import com.aman.devpulse.Entity.MonitoringApi;
import com.aman.devpulse.Entity.User;
import com.aman.devpulse.Repository.MonitoringApiRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MonitoringApiServiceTest {

    @InjectMocks
    private MonitoringApiService monitoringApiService;

    @Mock
    private MonitoringApiRepository monitoringApiRepository;

    @Test
    void shouldAddApiSuccessfully() {

        User user = new User();

        MonitoringApiRequestDTO dto =
                new MonitoringApiRequestDTO();

        dto.setApiName("Google");

        dto.setUrl(
                "https://google.com"
        );

        MonitoringApiService spyService =
                spy(monitoringApiService);

        doReturn(user)
                .when(spyService)
                .getCurrentUser();

        MonitoringApi api =
                new MonitoringApi();

        when(monitoringApiRepository.save(
                any(MonitoringApi.class)
        ))
                .thenReturn(api);

        MonitoringApi result =
                spyService.addApi(dto);

        assertNotNull(result);

        verify(monitoringApiRepository)
                .save(any());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {

        MonitoringApiRequestDTO dto =
                new MonitoringApiRequestDTO();

        MonitoringApiService spyService =
                spy(monitoringApiService);

        doThrow(
                new UserNotFoundException(
                        "User Not Found"
                )
        )
                .when(spyService)
                .getCurrentUser();

        assertThrows(
                UserNotFoundException.class,
                () ->
                        spyService.addApi(dto)
        );
    }

    @Test
    void shouldDeactivateApi() {

        MonitoringApi api =
                new MonitoringApi();

        api.setIsActive(true);

        MonitoringApiService spyService =
                spy(monitoringApiService);

        doReturn(api)
                .when(spyService)
                .validateOwnership(1L);

        when(
                monitoringApiRepository.findById(1L)
        )
                .thenReturn(
                        Optional.of(api)
                );

        spyService.deactivate(
                1L,
                false
        );

        assertFalse(
                api.getIsActive()
        );

        verify(
                monitoringApiRepository
        ).save(api);
    }

    @Test
    void shouldThrowExceptionWhenApiNotFound() {

        MonitoringApiService spyService =
                spy(monitoringApiService);

        doThrow(
                new ApiIdNotFoundException(
                        "Api Not Found"
                )
        )
                .when(spyService)
                .validateOwnership(1L);

        assertThrows(
                ApiIdNotFoundException.class,
                () ->
                        spyService.deactivate(
                                1L,
                                false
                        )
        );
    }
}
