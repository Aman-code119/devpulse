package com.aman.devpulse.DTO;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
public class UserDetailsDTO implements Serializable {

    private Long Id;
    private String name;
    private String email;
    private  String role;
    private LocalDateTime createdAt;
    private Long totalApis;
    private Long activeApis;
    private Long inActiveApis;
    private Long totalAlerts;
    private Long openAlerts;
    private Long resolvedAlerts;
    private long upApis;
    private Long downApis;

}
