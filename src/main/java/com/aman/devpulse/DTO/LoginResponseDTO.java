package com.aman.devpulse.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponseDTO {

    private String role;
    private String email;
    private String accessToken;
    private String refreshToken;
}
