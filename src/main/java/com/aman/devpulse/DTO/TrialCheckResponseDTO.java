package com.aman.devpulse.DTO;

import com.aman.devpulse.ENUM.ApiStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrialCheckResponseDTO {

    @Enumerated(EnumType.STRING)
    private ApiStatus status;

    private String suggestion;
    private String reason;
    private Integer statusCode;
    private Long responseTime;
    private int checksUsed;
    private int checksRemaining;


    private String responseBody;
}
