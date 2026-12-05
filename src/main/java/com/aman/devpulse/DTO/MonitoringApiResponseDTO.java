package com.aman.devpulse.DTO;

import com.aman.devpulse.ENUM.ApiStatus;
import com.aman.devpulse.ENUM.HttpMethodType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class MonitoringApiResponseDTO {

    private Long Id;
    private String apiName;
    private String url;
    private HttpMethodType method;
    private Integer monitoringInterval;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private ApiStatus currentStatus;
}
