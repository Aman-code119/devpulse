package com.aman.devpulse.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GlobalExceptionHandlerResponseDTO {

    private boolean success;
    private String message;
    private String error;

    private String reason;
    private String suggestion;
    private LocalDateTime timestamp;
}
