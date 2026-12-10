package com.aman.devpulse.service;

import com.aman.devpulse.ENUM.ApiStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiCheckResult {

    @Enumerated(EnumType.STRING)
    private ApiStatus status;

    private Integer statusCode;
    private Long responseTime;
    private String reason;
    private String suggestion;

    private String responseBody;
}
