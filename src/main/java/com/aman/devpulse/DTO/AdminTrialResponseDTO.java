package com.aman.devpulse.DTO;

import com.aman.devpulse.ENUM.ApiStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class AdminTrialResponseDTO {

    private Long id;
    private String ipAddress;
    private String testedUrl;

    @Enumerated(EnumType.STRING)
    private ApiStatus status;

    private Integer statusCode;
    private LocalDateTime createdAt;

}
