package com.aman.devpulse.DTO;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
public class AlertsResponseDTO implements Serializable {
    private Long alertId;
    private Long apiId;
    private String apiName;
    private String message;
    private String status;
    private String url;
    private LocalDateTime createdAt;
}
