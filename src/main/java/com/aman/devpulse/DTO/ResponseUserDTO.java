package com.aman.devpulse.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ResponseUserDTO {
    private Long Id;
    private String name;
    private String email;
    private String role;
    private LocalDateTime createdAt;
}
