package com.aman.devpulse.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class verifyOTPRequestDTO {

    private String email;
    private String otp;
    private String newPassword;
}
