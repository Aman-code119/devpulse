package com.aman.devpulse.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SendRegisterOtpRequestDTO {
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid Email address")
    private String email;
}
