package com.aman.devpulse.DTO;

import com.aman.devpulse.ENUM.ApiStatus;
import com.aman.devpulse.Entity.MonitoringApi;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResponseMonitoringLogDTO {

    private Long Id;
    private ApiStatus status;
    private Long responseTime; //150 ms
    private Integer statusCode;  //200,404 is tarah ssa
    private LocalDateTime createdAt;
    private String reason;
    private String suggestion;
}
