package com.aman.devpulse.DTO;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginDTO {

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid Email address")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
