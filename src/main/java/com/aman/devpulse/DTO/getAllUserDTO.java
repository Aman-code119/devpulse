package com.aman.devpulse.DTO;

import com.aman.devpulse.ENUM.UserStatus;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
public class getAllUserDTO implements Serializable {

    private Long Id;
    private String name;
    private String email;
    private  String role;
    private LocalDateTime createdAt;
    private UserStatus userStatus;
}
