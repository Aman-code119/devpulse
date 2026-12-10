package com.aman.devpulse.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {

    private String role;
    private String email;
    private String accessToken;
    private String refreshToken;

    private Boolean mustChangePassword;
}
