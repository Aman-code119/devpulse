package com.aman.devpulse.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class changePasswordRequestDTO {

    private String currentPassword;
    private String newPassword;
    private String confirmPassword;
}
